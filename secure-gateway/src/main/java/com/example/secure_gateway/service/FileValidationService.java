package com.example.secure_gateway.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Service
public class FileValidationService {

    private final Tika tika = new Tika();

    public String validateFile(MultipartFile file) {
        try {
            if(file.isEmpty()) return "File is empty";

            String detectedType = tika.detect(file.getInputStream());

            if(!detectedType.equals("application/pdf")){
                return "Hata bu bir pdf değil gerçek türü: " + detectedType;

            }

            return "Ok";
        }
        catch (IOException e) {
            return e.getMessage();
        }
    }

}


