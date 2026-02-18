package com.backend.dto.UserDTOS;

import jakarta.validation.constraints.NotBlank;

public class PasswordUpdateDTO {
    @NotBlank
    private String token;
    @NotBlank
    private String newPassword;

    public PasswordUpdateDTO(@NotBlank String token, @NotBlank String newPassword) {
        this.token = token;
        this.newPassword = newPassword;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    
}
