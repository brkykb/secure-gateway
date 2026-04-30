package com.example.secure_gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.secure_gateway.repository.FileRecordRepository;

import com.example.secure_gateway.model.FileRecord;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    private final FileRecordRepository fileRecordRepository;

    public AdminController(FileRecordRepository fileRecordRepository){
        this.fileRecordRepository = fileRecordRepository;
    }

    @GetMapping("/files")
    public List<FileRecord> list(){
        return fileRecordRepository.findAll();
    }

}
