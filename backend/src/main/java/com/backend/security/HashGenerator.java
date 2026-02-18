package com.backend.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class HashGenerator {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public static String generateHash(String password) {
        System.out.println("Generando hash para: " + password);
        return encoder.encode(password);
    }

    public static void main(String[] args) {
        System.out.println("Inicio hash generator...");
        String rawPassword = "admin123";
        String hashedPassword = generateHash(rawPassword);
        System.out.println("Contraseña original: " + rawPassword);
        System.out.println("Contraseña hasheada: " + hashedPassword);
    }
}
