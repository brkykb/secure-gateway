package com.example.secure_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SecureGatewayApplication {

	public static void main(String[] args) {
		String os = System.getProperty("os.name").toLowerCase();
		String profile = os.contains("win") ? "windows" : (os.contains("mac") ? "mac" : "linux");
		
		System.setProperty("spring.profiles.active", profile);
		System.out.println("🚀 Active Profile: " + profile);
		
		SpringApplication.run(SecureGatewayApplication.class, args);
	}

}
