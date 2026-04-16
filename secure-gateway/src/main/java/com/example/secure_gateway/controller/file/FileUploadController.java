package com.example.secure_gateway.controller.file;

import com.example.secure_gateway.service.core.image.ImageSecurityService;
import com.example.secure_gateway.service.core.pdf.PdfSecurityService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("api/files")
public class FileUploadController {

    private final PdfSecurityService pdfSecurityService;
    private final ImageSecurityService imageSecurityService;

    public FileUploadController(PdfSecurityService pdfSecurityService, ImageSecurityService imageSecurityService) {
        this.pdfSecurityService = pdfSecurityService;
        this.imageSecurityService = imageSecurityService;
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) {
        String contentType = file.getContentType();

        // Dosya türüne göre doğru güvenlik servisine yönlendiriyoruz
        if (contentType != null && contentType.contains("pdf")) {
            return pdfSecurityService.scanAndValidate(file);
        } else if (contentType != null && (contentType.contains("image/png") || contentType.contains("image/jpeg"))) {
            return imageSecurityService.scanAndValidate(file);
        }

        return "Hata: Desteklenmeyen dosya türü!";
    }
}
