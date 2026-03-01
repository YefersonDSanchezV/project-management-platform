package com.backend.dto.auth;

import com.backend.dto.UserDTOS.UserResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class AuthResponse {
    private UserResponseDTO user;
    private String accessToken;
    private String refreshToken;
}
