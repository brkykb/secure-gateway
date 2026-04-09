package com.example.secure_gateway.controller;
import com.example.secure_gateway.service.FileValidationService;
import com.example.secure_gateway.service.pdf.PdfSecurityService;


import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("api/files")
public class FileUploadController {

    // 1. Yeni Şefi Tanımla
    private final PdfSecurityService pdfSecurityService;

// 2. Constructor'da Sadece Şefi İste (Eski validationService'i silebilirsin)
    public FileUploadController(PdfSecurityService pdfSecurityService) {
        this.pdfSecurityService = pdfSecurityService;
    }

// 3. Metodu Güncelle
    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) {
    // Tüm yükü artık şefe devrediyoruz!
    return pdfSecurityService.scanAndValidate(file);
}




}
