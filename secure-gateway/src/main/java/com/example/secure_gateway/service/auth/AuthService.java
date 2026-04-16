package com.example.secure_gateway.service.auth;

import com.example.secure_gateway.dto.RegisterRequest;
import com.example.secure_gateway.model.Role;
import com.example.secure_gateway.model.User;
import com.example.secure_gateway.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String register(RegisterRequest request){

        if(userRepository.findByUsername(request.getUsername()).isPresent()){
            return "Hata: Bu kullanıcı adı zaten kullanılıyor";
        }

        User newUser = new User();
        newUser.setUsername(request.getUsername());
        newUser.setEmail(request.getEmail());

        newUser.setPassword(passwordEncoder.encode(request.getPassword()));

        newUser.setRoles(Set.of(Role.USER));

        userRepository.save(newUser);

        return "Kayıt işlemi başarıyla tamamlandı.";
    }
} 
