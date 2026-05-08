package com.example.secure_gateway.service.core;

import com.example.secure_gateway.model.FileRecord;
import com.example.secure_gateway.repository.FileRecordRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class FileService {

    private final FileRecordRepository fileRecordRepository;

    public FileService(FileRecordRepository fileRecordRepository) {
        this.fileRecordRepository = fileRecordRepository;
    }

    public List<FileRecord> getUserFiles(String email) {
        return fileRecordRepository.findByUploaderEmail(email);
    }

    public Map<String, Long> getUserStats(String email) {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", fileRecordRepository.countByUploaderEmail(email));
        stats.put("safe", fileRecordRepository.countByUploaderEmailAndStatus(email, "CLEAN"));
        stats.put("malicious", fileRecordRepository.countByUploaderEmailAndStatus(email, "QUARANTINED"));
        return stats;
    }
}
