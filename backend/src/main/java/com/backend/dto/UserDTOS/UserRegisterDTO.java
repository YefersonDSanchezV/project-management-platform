package com.backend.dto.UserDTOS;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class UserRegisterDTO {
    @NotBlank
    private String name;
    @NotBlank
    private String telephone;
    @Email
    @NotBlank
    private String email;
    @NotBlank
    private String password;

    private String avatar_url;
    private String rol;

    
    public UserRegisterDTO(@NotBlank String name, @NotBlank String telephone, @Email @NotBlank String email,
            @NotBlank String password, String avatar_url, String rol) {
        this.name = name;
        this.telephone = telephone;
        this.email = email;
        this.password = password;
        this.avatar_url = avatar_url;
        this.rol = rol;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getTelephone() {
        return telephone;
    }
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
    public String getRol() {
        return rol;
    }
    public void setRol(String rol) {
        this.rol = rol;
    }
    public String getAvatar_url() {
        return avatar_url;
    }
    public void setAvatar_url(String avatar_url) {
        this.avatar_url = avatar_url;
    }
    
    
    
}
