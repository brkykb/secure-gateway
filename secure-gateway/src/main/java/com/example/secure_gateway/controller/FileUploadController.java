package com.example.secure_gateway.controller;
import com.example.secure_gateway.service.FileValidationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("api/files")
public class FileUploadController {

    private final FileValidationService validationService;

    public FileUploadController(FileValidationService validationService) {
        this.validationService = validationService;
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file){
        return validationService.validateFile(file);
    }

}
