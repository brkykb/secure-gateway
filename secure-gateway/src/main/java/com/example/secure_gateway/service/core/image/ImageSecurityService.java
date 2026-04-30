package com.example.secure_gateway.service.core.image;

import com.example.secure_gateway.service.core.FileValidationService;
import com.example.secure_gateway.service.core.YaraScannerService;
import com.example.secure_gateway.service.notification.NotificationService;

import jakarta.annotation.PostConstruct;

import com.example.secure_gateway.repository.FileRecordRepository;
import com.example.secure_gateway.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
import com.example.secure_gateway.model.FileRecord;
import java.util.UUID;
import java.nio.file.StandardCopyOption;


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import java.nio.file.Paths;

@Service
public class ImageSecurityService {

    private final YaraScannerService yaraScannerService;
    private final FileValidationService validationService;
    private final ImageSanitizerService sanitizerService;
    private final NotificationService notificationService;
    private final FileRecordRepository fileRecordRepository;

    @Value("${app.storage.uploads}")
    private String uploadsDir;
    
    @Value("${app.storage.quarantine}")
    private String quarantineDir;

    

    public ImageSecurityService(YaraScannerService yaraScannerService, 
                                FileValidationService validationService, 
                                ImageSanitizerService sanitizerService, 
                                NotificationService notificationService,
                                FileRecordRepository fileRecordRepository
                                ) {
        this.yaraScannerService = yaraScannerService;
        this.validationService = validationService;
        this.sanitizerService = sanitizerService;
        this.notificationService = notificationService;
        this.fileRecordRepository = fileRecordRepository;

    }

    @PostConstruct
        public void init(){
            try{
                Files.createDirectories(Paths.get(uploadsDir));

                Files.createDirectories(Paths.get(quarantineDir));
            }catch (IOException e){
                throw new RuntimeException("Klasörler oluşturulmadı!",e);
            }
        }

    /**
     * Görseli Tika, YARA ve Sanitizer aşamalarından geçirir.
     */
    public String scanAndValidate(MultipartFile file, String getEmail) {
        // 1. Tika ile genel kontrol (Zaten senin düzelttiğin FileValidationService çalışacak)
        String validationResult = validationService.validateFile(file);
        if (!validationResult.equals("Ok")) {
            return validationResult;
        }

        Path tempFile = null;
                try {
            // 2. YARA taraması için geçici dosya oluştur
            tempFile = Files.createTempFile("img_upload_", "_" + file.getOriginalFilename());
            file.transferTo(tempFile.toFile());

            // UUID ile benzersiz dosya adı oluştur ve Veritabanı Kaydı (FileRecord) Hazırla
            String uniqueFilename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            
            FileRecord record = new FileRecord();
            record.setOriginalName(file.getOriginalFilename());
            record.setUploaderEmail(getEmail);

            // 3. YARA ile zararlı imza araması
            List<String> matches = yaraScannerService.scanImage(tempFile.toFile());
            if (!matches.isEmpty()) {
                // ZARARLI: Karantinaya taşı
                Path quarantinePath = Paths.get(quarantineDir, uniqueFilename);
                Files.move(tempFile, quarantinePath, StandardCopyOption.REPLACE_EXISTING);
                
                record.setStoredPath(quarantinePath.toString());
                record.setStatus("QUARANTINED");
                fileRecordRepository.save(record);

                notificationService.sendNotifications(file.getOriginalFilename(), "Analiz Tamamlandı: Virüs Bulundu", getEmail);
                return "TEHLİKE! Görselde zararlı paternler bulundu: " + String.join(", ", matches);
            }

            // 4. Görseli dezenfekte et (Re-encoding)
            String contentType = file.getContentType();
            String format = (contentType != null && contentType.contains("png")) ? "png" : "jpg";
            
            byte[] safeImageBytes = sanitizerService.sanitizeImage(tempFile.toFile(), format);

            // 5. TEMİZ: Dezenfekte edilmiş görseli Uploads klasörüne kaydet
            Path uploadPath = Paths.get(uploadsDir, uniqueFilename);
            Files.write(uploadPath, safeImageBytes); // Yeni temiz byte'ları klasöre dosya olarak yazıyoruz
            
            record.setStoredPath(uploadPath.toString());
            record.setStatus("CLEAN");
            fileRecordRepository.save(record);

            notificationService.sendNotifications(file.getOriginalFilename(), "Görsel Güvenlik Analizi Tamamlandı: TEMİZ", getEmail);
            return "Görsel Temizlendi ve GÜVENLİ.";

        } catch (IOException e) {
            return "İşlem sırasında hata oluştu: " + e.getMessage();
        } finally {
            // Geçici dosyayı temizle
            if (tempFile != null) {
                try { Files.deleteIfExists(tempFile); } catch (IOException ignored) {}
            }
        }
    }
}
