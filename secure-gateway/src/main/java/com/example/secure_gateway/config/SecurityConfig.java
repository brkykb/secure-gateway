package com.example.secure_gateway.config;

import com.example.secure_gateway.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    // Ortak alet çantasına (Bean) şifre şifreleyiciyi ekliyoruz
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Statik kaynaklar ve Auth sayfalarına herkes erişebilir
                        .requestMatchers("/", "/index.html", "/style.css", "/script.js").permitAll()
                        .requestMatchers("/login.html", "/register.html", "/auth.css", "/auth.js").permitAll()
                        .requestMatchers("/api/auth/register", "/api/auth/me").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()

                        // Kritik admin işlemleri (Örnek: Logları temizleme)
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Geri kalan her yer için en azından USER rolü şart
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .httpBasic(basic -> {});

        return http.build();
    }
}
