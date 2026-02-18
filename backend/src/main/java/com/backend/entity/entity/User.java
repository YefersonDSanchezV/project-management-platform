package com.backend.entity.entity;

import java.time.LocalDateTime;

import com.backend.entity.enums.RoleEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(length = 100)
    private String name;

    @Column(length = 255, unique = true)
    private String email;

    @Column(length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private RoleEnum rol;

    @Column(nullable = false)
    private Boolean statusAccount = false;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    private LocalDateTime lastAccessDate;

    @Column(length = 255)
    private String telephone;

    @Column(length = 255)
    private String avatar_url;

    @Column(length = 255)
    private String tokenResetPassword;

    @Column
    private LocalDateTime tokenExpiracion;

    @Column(nullable = false)
    private Boolean emailVerified = false;
    
    @Column(length=6)
    private String emailVerificationCode;

    @Column
    private LocalDateTime emailVerificationCodeExpiry;

    @Column(nullable = false)
    private int failedAttempts = 0;

    @Column
    private LocalDateTime LockTime;

    @Column(length = 255)
    private String refreshToken;

    @Column
    private LocalDateTime refreshTokenExpiry;

}
