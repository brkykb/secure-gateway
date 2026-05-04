package com.example.secure_gateway.repository;

import com.example.secure_gateway.model.FileRecord;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.support.JpaRepositoryConfigurationAware;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FileRecordRepository extends JpaRepository<FileRecord, Long>{
    long countByUploaderEmail(String email);
    long countByUploaderEmailAndStatus(String email, String status);

    List<FileRecord> findByUploaderEmail(String email);
}
