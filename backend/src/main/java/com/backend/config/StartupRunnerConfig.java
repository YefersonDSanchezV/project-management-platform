package com.backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.backend.security.HashGenerator;

@Configuration
public class StartupRunnerConfig {
    
    @Bean
    public CommandLineRunner runAtStartup() {
        return args -> {
            String rawPassword = "admin123";
            String hashedPassword = HashGenerator.generateHash(rawPassword);
            System.out.println("Contraseña original: " + rawPassword);
            System.out.println("Contraseña hasheada: " + hashedPassword);
        };
    }
}
