package com.example.secure_gateway.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class PdfSecurityService {

    private final YaraScannerService yaraScannerService;
    private final FileValidationService validationService;

    public PdfSecurityService(YaraScannerService yaraScannerService, FileValidationService validationService) {
        this.yaraScannerService = yaraScannerService;
        this.validationService = validationService;
    }


    /**
     * PDF dosyasını hem Tika (Format) hem de YARA (Zararlı Yazılım) ile tarar.
     */
    public String scanAndValidate(MultipartFile file) {
        String validationResult = validationService.validateFile(file);
        if(!validationResult.equals("Ok")){
            return validationResult;
        }
        Path tempFile = null;
        try {
            // 1. Geçiçi bir dosya oluşturuyoruz (YARA fiziksel dosyaya ihtiyaç duyar)
            tempFile = Files.createTempFile("upload_", "_" + file.getOriginalFilename());
            file.transferTo(tempFile.toFile());

            // 2. YARA ile tarama yapıyoruz
            List<String> matches = yaraScannerService.scanFile(tempFile.toFile());

            // 3. Geçici dosyayı siliyoruz (Güvenlik ve temizlik için)
            Files.deleteIfExists(tempFile);

            // 4. Sonuçları değerlendiriyoruz
            if (!matches.isEmpty()) {
                return "TEHLİKE! Dosyada şu zararlı paternler bulundu: " + String.join(", ", matches);
            }

            return "Dosya Temiz Görünüyor (YARA taraması başarılı).";

        } catch (IOException e) {
            return "Hata oluştu: " + e.getMessage();
        } finally {
            // Her ihtimale karşı temizlik
            if (tempFile != null) {
                try { Files.deleteIfExists(tempFile); } catch (IOException ignored) {}
            }
        }
    }
}
