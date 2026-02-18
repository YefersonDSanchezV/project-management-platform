package com.backend.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.backend.dto.EmailDTOS.EmailVerificationDTO;
import com.backend.entity.entity.User;
import com.backend.repository.UserRepository;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserRepository userRepository;

    public void sendEmail(String destination, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(destination);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    public void verifyEmail(EmailVerificationDTO dto) {

        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (user.getEmailVerificationCodeExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("El codigo de verificacion ha expirado");
        }

        if (!user.getEmailVerificationCode().equals(dto.getCode())) {
            throw new RuntimeException("Codigo de verificacion invalido");
        }

        user.setEmailVerified(true);
        user.setStatusAccount(true);
        user.setEmailVerificationCode(null);
        user.setEmailVerificationCodeExpiry(null);

        userRepository.save(user);

    }
}
