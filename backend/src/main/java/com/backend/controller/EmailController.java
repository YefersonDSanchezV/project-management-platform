package com.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.dto.EmailDTOS.EmailVerificationDTO;
import com.backend.service.EmailService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/emails")
public class EmailController {

    @Autowired
    private com.backend.service.UserService userService;

    @PostMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestBody @Valid EmailVerificationDTO dto) {
        userService.verifyEmail(dto);
        return ResponseEntity.ok("Correo verificado exitosamente");
    }
}
