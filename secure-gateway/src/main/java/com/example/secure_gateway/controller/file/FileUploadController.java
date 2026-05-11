package com.example.secure_gateway.controller.file;

import com.example.secure_gateway.model.FileRecord;
import com.example.secure_gateway.service.core.FileService;
import com.example.secure_gateway.service.core.image.ImageSecurityService;
import com.example.secure_gateway.service.core.pdf.PdfSecurityService;
import com.example.secure_gateway.repository.UserRepository;
import com.example.secure_gateway.model.User;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("api/files")
public class FileUploadController {

    private final PdfSecurityService pdfSecurityService;
    private final ImageSecurityService imageSecurityService;
    private final UserRepository userRepository;
    private final FileService fileService;

    public FileUploadController(PdfSecurityService pdfSecurityService, ImageSecurityService imageSecurityService,
            UserRepository userRepository, FileService fileService) {
        this.pdfSecurityService = pdfSecurityService;
        this.imageSecurityService = imageSecurityService;
        this.userRepository = userRepository;
        this.fileService = fileService;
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

    @GetMapping("/my-files")
    public List<FileRecord> getMyFiles(Principal principal) {
        String username = principal.getName();
        String userEmail = userRepository.findByUsername(username).map(User::getEmail).orElse("");
        return fileService.getUserFiles(userEmail);
    }

    @GetMapping("/stats")
    public Map<String, Long> getMyStats(Principal principal) {
        String username = principal.getName();
        String userEmail = userRepository.findByUsername(username).map(User::getEmail).orElse("");
        return fileService.getUserStats(userEmail);
    }

        // 1. DOSYA İNDİRME ENDPOINT'I
    @GetMapping("/download/{id}")
    public ResponseEntity<org.springframework.core.io.Resource> downloadFile(@PathVariable Long id, java.security.Principal principal) {
        String username = principal.getName();
        String userEmail = userRepository.findByUsername(username).map(User::getEmail).orElse("");

        // Servis üzerinden dosyayı bul ve yetki kontrolü yap
        com.example.secure_gateway.model.FileRecord record = fileService.getFileForUser(id, userEmail);
        
        java.nio.file.Path path = java.nio.file.Paths.get(record.getStoredPath());
        org.springframework.core.io.Resource resource = new org.springframework.core.io.FileSystemResource(path);

        return org.springframework.http.ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.parseMediaType("application/octet-stream"))
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + record.getOriginalName() + "\"")
                .body(resource);
    }

    // 2. DOSYA SİLME ENDPOINT'I
    @DeleteMapping("/{id}")
    public org.springframework.http.ResponseEntity<String> deleteFile(@PathVariable Long id, java.security.Principal principal) {
        String username = principal.getName();
        String userEmail = userRepository.findByUsername(username).map(User::getEmail).orElse("");

        fileService.deleteFile(id, userEmail);
        return org.springframework.http.ResponseEntity.ok("Dosya başarıyla silindi.");
    }

}
