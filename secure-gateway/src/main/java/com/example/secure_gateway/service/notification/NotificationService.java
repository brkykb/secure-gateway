package com.example.secure_gateway.service.notification;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;

import jakarta.validation.constraints.Email;

import java.util.HashMap;
import java.util.Map;


@Service
public class NotificationService {
    @Value("${n8n.webhook.url}")
    private String n8nurl;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendNotifications(String fileName, String status, String email) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dosyaAdı", fileName);
        payload.put("durum", status);
        payload.put("zaman", java.time.LocalDateTime.now().toString());
        payload.put("email", email);

        try {
            restTemplate.postForEntity(n8nurl,payload, String.class);
            System.out.println("n8n bildirimi başarıyla gönderildi: " + fileName);
        } catch (Exception e) {
            System.err.println("n8n bildirimi gönderilirken hata oluştu: " +e.getMessage());
        }
    
        
    }
}
