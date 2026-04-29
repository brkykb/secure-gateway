package com.example.secure_gateway.service.core.pdf;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.secure_gateway.model.FileRecord;
import com.example.secure_gateway.repository.FileRecordRepository;
import com.example.secure_gateway.service.core.FileValidationService;
import com.example.secure_gateway.service.core.YaraScannerService;
import com.example.secure_gateway.service.notification.NotificationService;

import jakarta.annotation.PostConstruct;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class PdfSecurityService {

    private final YaraScannerService yaraScannerService;
    private final FileValidationService validationService;
    private final PdfSanitizerService sanitizerService;
    private final NotificationService notificationService;
    private final FileRecordRepository fileRecordRepository;

    @Value("${app.storage.uploads}")
    private String uploadsDir;

    @Value("${app.storage.quarantine}")
    private String quarantineDir;

    public PdfSecurityService(YaraScannerService yaraScannerService, FileValidationService validationService,
            PdfSanitizerService pdfSanitizerService, NotificationService notificationService, FileRecordRepository fileRecordRepository) {
        this.yaraScannerService = yaraScannerService;
        this.validationService = validationService;
        this.sanitizerService = pdfSanitizerService;
        this.notificationService = notificationService;
        this.fileRecordRepository = fileRecordRepository;
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(uploadsDir));
            Files.createDirectories(Paths.get(quarantineDir));
        } catch (IOException e) {
            throw new RuntimeException("Klasörler oluşturulamadı!", e);
        }
    }

    public String scanAndValidate(MultipartFile file, String getEmail) {
        String validationResult = validationService.validateFile(file);
        if (!validationResult.equals("Ok")) {
            return validationResult;
        }
        
        Path tempFile = null;
        try {
            tempFile = Files.createTempFile("upload_", "_" + file.getOriginalFilename());
            file.transferTo(tempFile.toFile());

            List<String> matches = yaraScannerService.scanPdf(tempFile.toFile());

            FileRecord record = new FileRecord();
            record.setOriginalName(file.getOriginalFilename());
            record.setUploaderEmail(getEmail);
            
            // Aynı isimde iki dosya atılırsa çakışmasın diye başına rastgele UUID ekliyoruz
            String uniqueFilename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();

            if (!matches.isEmpty()) {
                // Virüslü dosya - Karantinaya taşı
                Path quarantinePath = Paths.get(quarantineDir, uniqueFilename);
                Files.move(tempFile, quarantinePath, StandardCopyOption.REPLACE_EXISTING);
                
                record.setStoredPath(quarantinePath.toString());
                record.setStatus("QUARANTINED");
                fileRecordRepository.save(record);
                
                notificationService.sendNotifications(file.getOriginalFilename(), "Analiz Tamamlandı: Virüs Bulundu", getEmail);
                return "TEHLIKE! Dosyada şu zararlı paternler bulundu: " + String.join(", ", matches);
            }

            // Temiz dosya - Uploads klasörüne taşı
            Path uploadPath = Paths.get(uploadsDir, uniqueFilename);
            Files.move(tempFile, uploadPath, StandardCopyOption.REPLACE_EXISTING);
            
            record.setStoredPath(uploadPath.toString());
            record.setStatus("CLEAN");
            fileRecordRepository.save(record);

            notificationService.sendNotifications(file.getOriginalFilename(), "Analiz Tamamlandı: Temiz", getEmail);
            return "Dosya Temiz Görünüyor.";

        } catch (IOException e) {
            return "Hata oluştu: " + e.getMessage();
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {}
            }
        }
    }
}
