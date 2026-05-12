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

    public void deleteFile(Long id, String email) {
        // 1. Dosya kaydını veri tabanından bul
        FileRecord record = fileRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dosya bulunamadı!"));

        // 2. Güvenlik: Dosya gerçekten bu kullanıcıya mı ait?
        if (!record.getUploaderEmail().equals(email)) {
            throw new RuntimeException("Bu dosyayı silmeye yetkiniz yok!");
        }

        // 3. Fiziksel dosyayı diskten sil
        try {
            java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get(record.getStoredPath()));
        } catch (java.io.IOException e) {
            throw new RuntimeException("Dosya diskten silinirken hata oluştu: " + e.getMessage());
        }

        // 4. Veri tabanı kaydını sil
        fileRecordRepository.delete(record);
    }

    public FileRecord getFileForUser(Long id, String email) {
        FileRecord record = fileRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dosya bulunamadı!"));

        if (!record.getUploaderEmail().equals(email)) {
            throw new RuntimeException("Bu dosyaya erişim yetkiniz yok!");
        }

        if ("QUARANTINED".equals(record.getStatus())) {
            throw new RuntimeException(
                    "TEHLİKE: Bu dosya zaralı içerik nedeniyle karantinaya alınmıştır ve indirilemez!");
        }

        return record;
    }
}
