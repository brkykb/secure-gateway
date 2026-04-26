package com.example.secure_gateway.service.core;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class YaraScannerService {

    @Value("${yara.executable}")
    private String yaraExecutable;

    @Value("${yara.rules.pdf}")
    private String rulesPathPdf;

    @Value("${yara.rules.image}")
    private String rulesPathImage;

    public List<String> scanPdf(File file){
        return scanFile(file, rulesPathPdf);
    }

    public List<String> scanImage(File file){
        return scanFile(file, rulesPathImage);
    }

    public List<String> scanFile(File targetFile, String rulesPath) {
        List<String> matches = new ArrayList<>();

        try {
            ProcessBuilder pb = new ProcessBuilder(
                    yaraExecutable,
                    rulesPath,
                    targetFile.getAbsolutePath());

            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.trim().isEmpty()) {
                        matches.add(line.trim());
                    }
                }
            }

            process.waitFor();

        } catch (Exception e) {
            System.err.println("YARA taraması sırasında hata: " + e.getMessage());
        }

        return matches;
    }
}
