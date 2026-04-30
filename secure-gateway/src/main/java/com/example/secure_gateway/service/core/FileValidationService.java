package com.example.secure_gateway.service.core;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@Service
public class FileValidationService {

    private final Tika tika = new Tika();
    List<String> allowedTypes = List.of("application/pdf","image/png","image/jpeg");

    public String validateFile(MultipartFile file) {
        try {
            if(file.isEmpty()) return "File is empty";

            String detectedType = tika.detect(file.getInputStream());

            if(!allowedTypes.contains(detectedType)){
                return "Hata: Desteklenmeyen dosya türü: " + detectedType;
            }

            return "Ok";
        }
        catch (IOException e) {
            return e.getMessage();
        }
    }

}


