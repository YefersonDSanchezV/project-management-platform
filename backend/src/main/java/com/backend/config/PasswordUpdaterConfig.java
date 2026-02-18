package com.backend.config;

import com.backend.repository.UserRepository;
import com.backend.entity.entity.User;
import com.backend.security.HashGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class PasswordUpdaterConfig {

    @Autowired
    private UserRepository userRepository;

    @Bean
    public CommandLineRunner updateAdminPassword() {
        return args -> {
            String adminEmail = "jedasanvil20@gmail.com";
            String rawPassword = "admin123";
            String hashedPassword = HashGenerator.generateHash(rawPassword);

            User admin = userRepository.findByEmail(adminEmail).orElse(null);
            if (admin != null) {
                    if (!new BCryptPasswordEncoder().matches(rawPassword, admin.getPasswordHash())) {
                    admin.setPasswordHash(hashedPassword);
                    userRepository.save(admin);
                    System.out.println("Contraseña del admin actualizada automáticamente.");
                }
            } else {
                System.out.println("Usuario administrador no encontrado.");
            }
        };
    }
}
