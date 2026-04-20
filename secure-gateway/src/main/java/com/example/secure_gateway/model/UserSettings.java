package com.example.secure_gateway.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "user_setting")
public class UserSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean emailNotifications = false;

    private boolean telegramNotifications = false;

    @OneToOne(mappedBy = "settings")
    private User user;
}
