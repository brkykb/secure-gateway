package com.example.secure_gateway.controller.auth;

import com.example.secure_gateway.dto.RegisterRequest;
import com.example.secure_gateway.service.auth.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")

public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request){
        return authService.register(request);
    }

    @PostMapping("/login")
    public String login(){
        return "Giriş başarılı! Hoş geldin.";
    }

    

    @GetMapping("/me")
    public String me(){
        return "Sisteme giriş yapmış durumdasın, hoş geldin!";
    }
}
