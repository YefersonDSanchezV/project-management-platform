package com.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.dto.UserDTOS.PasswordResetRequestDTO;
import com.backend.dto.UserDTOS.PasswordUpdateDTO;
import com.backend.dto.UserDTOS.UserLoginDTO;
import com.backend.dto.UserDTOS.UserRegisterDTO;
import com.backend.dto.UserDTOS.UserResponseDTO;
import com.backend.dto.UserDTOS.UserUpdateProfileDTO;
import com.backend.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserLoginDTO dto) {
        try {
            return ResponseEntity.ok(userService.loginUser(dto));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Credenciales inválidas o cuenta no disponible");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@RequestBody @Valid UserRegisterDTO dto) {
        userService.registerUser(dto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/recover-password")
    public ResponseEntity<Void> enviarResetToken(@RequestBody @Valid PasswordResetRequestDTO dto) {
        userService.enviarResetPasswordEmail(dto.getEmail());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/recover-acount")
    public ResponseEntity<Void> recoverAccount(@RequestBody @Valid PasswordResetRequestDTO dto) {
        userService.requestAccountRecovery(dto.getEmail());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/update-password")
    public ResponseEntity<Void> updatePassword(@RequestBody @Valid PasswordUpdateDTO dto) {
        userService.updatePassword(dto);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/update-profile")
    public ResponseEntity<UserResponseDTO> updateProfile(Long id, @RequestBody @Valid UserUpdateProfileDTO dto) {
        return ResponseEntity.ok(userService.updateProfile(id, dto));
    }

}
