package com.example.secure_gateway.config;

import com.example.secure_gateway.model.Role;
import com.example.secure_gateway.model.User;
import com.example.secure_gateway.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Eğer hiç kullanıcı yoksa bir admin ve bir normal kullanıcı oluşturalım
            if (userRepository.count() == 0) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEmail("berkaykarabulut@turksat.com.tr");
                admin.setRoles(Set.of(Role.ADMIN, Role.USER));

                User user = new User();
                user.setUsername("user");
                user.setPassword(passwordEncoder.encode("user123"));
                user.setEmail("berkaykarabulut2003@gmail.com");
                user.setRoles(Set.of(Role.USER));

                userRepository.save(admin);
                userRepository.save(user);

                System.out
                        .println("Sistem ilk kurulumu tamamlandı: 'admin/admin123' ve 'user/user123' hesapları hazır.");
            }
        };
    }
}
