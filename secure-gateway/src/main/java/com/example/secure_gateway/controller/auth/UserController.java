package com.example.secure_gateway.controller.auth;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private final com.example.secure_gateway.repository.UserRepository userRepository;
    private final com.example.secure_gateway.repository.FileRecordRepository fileRecordRepository;

    public UserController(com.example.secure_gateway.repository.UserRepository userRepository,
                          com.example.secure_gateway.repository.FileRecordRepository fileRecordRepository) {
        this.userRepository = userRepository;
        this.fileRecordRepository = fileRecordRepository;
    }

    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(Authentication authentication) {
        if (authentication == null) {
            return Map.of("authenticated", false);
        }

        return Map.of(
            "username", authentication.getName(),
            "roles", authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList()),
            "authenticated", true
        );
    }

    @GetMapping("/profile")
    public Map<String, Object> getProfileDetails(Authentication authentication) {
        if (authentication == null) return Map.of("authenticated", false);

        String username = authentication.getName();
        var user = userRepository.findByUsername(username).orElseThrow();
        String email = user.getEmail();

        // İstatistikleri Repository'den çekiyoruz
        long totalFiles = fileRecordRepository.countByUploaderEmail(email);
        long safeFiles = fileRecordRepository.countByUploaderEmailAndStatus(email, "CLEAN");

        return Map.of(
            "username", username,
            "email", email,
            "roles", authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()),
            "totalFiles", totalFiles,
            "safeFiles", safeFiles
        );
    }
}
