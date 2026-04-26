package com.example.secure_gateway.service.core.pdf;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.secure_gateway.service.core.FileValidationService;
import com.example.secure_gateway.service.core.YaraScannerService;
import com.example.secure_gateway.service.notification.NotificationService;
import com.example.secure_gateway.model.User;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class PdfSecurityService {

    private final YaraScannerService yaraScannerService;
    private final FileValidationService validationService;
    private final PdfSanitizerService sanitizerService;
    private final NotificationService notificationService;

    public PdfSecurityService(YaraScannerService yaraScannerService, FileValidationService validationService,
            PdfSanitizerService pdfSanitizerService, NotificationService notificationService) {
        this.yaraScannerService = yaraScannerService;
        this.validationService = validationService;
        this.sanitizerService = pdfSanitizerService;
        this.notificationService = notificationService;

    }

    /**
     * PDF dosyasını hem Tika (Format) hem de YARA (Zararlı Yazılım) ile tarar.
     */
    public String scanAndValidate(MultipartFile file, String getEmail) {
        String validationResult = validationService.validateFile(file);
        if (!validationResult.equals("Ok")) {
            return validationResult;
        }
        Path tempFile = null;
        try {
            // 1. Geçiçi bir dosya oluşturuyoruz (YARA fiziksel dosyaya ihtiyaç duyar)
            tempFile = Files.createTempFile("upload_", "_" + file.getOriginalFilename());
            file.transferTo(tempFile.toFile());

            // 2. YARA ile tarama yapıyoruz
            List<String> matches = yaraScannerService.scanPdf(tempFile.toFile());

            // 4. Sonuçları değerlendiriyoruz
            if (!matches.isEmpty()) {
                return "TEHLIKE! Dosyada şu zararlı paternler bulundu: " + String.join(", ", matches);
            }

            try {
                byte[] safePdfBytes = sanitizerService.sanitizePdf(tempFile.toFile());
            } catch (Exception e) {
                return "Dezenfeksiyon sırasında hata oluştu: " + e.getMessage();
            }
            notificationService.sendNotifications(file.getOriginalFilename(), "Analiz Tamamlandı: " + matches.isEmpty(),
                    getEmail);
            return "Dosya Temiz Görünüyor.";

        } catch (IOException e) {
            return "Hata oluştu: " + e.getMessage();
        } finally {
            // Her ihtimale karşı temizlik
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                }
            }
        }
    }
}
