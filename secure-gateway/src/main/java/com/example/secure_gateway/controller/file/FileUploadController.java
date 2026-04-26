package com.example.secure_gateway.controller.file;

import com.example.secure_gateway.service.core.image.ImageSecurityService;
import com.example.secure_gateway.service.core.pdf.PdfSecurityService;
import com.example.secure_gateway.repository.UserRepository;
import com.example.secure_gateway.model.User;

import java.security.Principal;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("api/files")
public class FileUploadController {

    private final PdfSecurityService pdfSecurityService;
    private final ImageSecurityService imageSecurityService;
    private final UserRepository userRepository;

    public FileUploadController(PdfSecurityService pdfSecurityService, ImageSecurityService imageSecurityService,
            UserRepository userRepository) {
        this.pdfSecurityService = pdfSecurityService;
        this.imageSecurityService = imageSecurityService;
        this.userRepository = userRepository;

    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file, Principal principal) {
        String contentType = file.getContentType();
        String username = principal.getName();
        String userEmail = userRepository.findByUsername(username).map(User::getEmail).orElse("varsayilan@gmail.com");

        // Dosya türüne göre doğru güvenlik servisine yönlendiriyoruz
        if (contentType != null && contentType.contains("pdf")) {
            return pdfSecurityService.scanAndValidate(file, userEmail);
        } else if (contentType != null && (contentType.contains("image/png") || contentType.contains("image/jpeg"))) {
            return imageSecurityService.scanAndValidate(file, userEmail);
        }

        return "Hata: Desteklenmeyen dosya türü!";
    }
}
