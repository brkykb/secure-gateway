package com.example.secure_gateway.security;

import com.example.secure_gateway.model.User;
import com.example.secure_gateway.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    // Veritabanına ulaşabilmek için Repository'mizi buraya çağırıyoruz (Enjeksiyon)
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Spring Security bu metodu otomatik çağırır: "Bana şu isimli kullanıcıyı getir" der.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        
        // 1. ADIM: Veritabanına soruyoruz.
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Böyle bir kullanıcı yok: " + username));

        // 2. ADIM: Bizim User'ı, Spring'in anladığı 'UserDetails' formatına dönüştürüyoruz.
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword()) // Veritabanındaki şifreyi verdik
                .roles(user.getRoles().stream().map(Enum::name).toArray(String[]::new)) // Rolleri verdik
                .build(); // Paketi tamamladık ve Spring'e yolladık.
    }
}
