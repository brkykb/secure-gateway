package com.example.secure_gateway.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "file_records")
@Data

public class FileRecord{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    private String originalName;
    private String storedPath;
    private String status;

    private String uploaderEmail;
    private LocalDateTime uploadTime;

    @PrePersist
    protected void onCreate(){
        uploadTime = LocalDateTime.now();
    }
    
}
