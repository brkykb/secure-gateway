package com.example.secure_gateway.service.core.image;

import com.example.secure_gateway.service.core.FileValidationService;
import com.example.secure_gateway.service.core.YaraScannerService;
import com.example.secure_gateway.service.notification.NotificationService;
import com.example.secure_gateway.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class ImageSecurityService {

    private final YaraScannerService yaraScannerService;
    private final FileValidationService validationService;
    private final ImageSanitizerService sanitizerService;
    private final NotificationService notificationService;


    public ImageSecurityService(YaraScannerService yaraScannerService, 
                                FileValidationService validationService, 
                                ImageSanitizerService sanitizerService, 
                                NotificationService notificationService
                                ) {
        this.yaraScannerService = yaraScannerService;
        this.validationService = validationService;
        this.sanitizerService = sanitizerService;
        this.notificationService = notificationService;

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

            // 3. YARA ile zararlı imza araması
            List<String> matches = yaraScannerService.scanImage(tempFile.toFile());
            if (!matches.isEmpty()) {
                return "TEHLİKE! Görselde zararlı paternler bulundu: " + String.join(", ", matches);
            }

            // 4. Görseli dezenfekte et (Re-encoding)
            // Format bilgisini alıyoruz (png/jpeg)
            String contentType = file.getContentType();
            String format = (contentType != null && contentType.contains("png")) ? "png" : "jpg";
            
            byte[] safeImageBytes = sanitizerService.sanitizeImage(tempFile.toFile(), format);

            // 5. Bildirim gönder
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
