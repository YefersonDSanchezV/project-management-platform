package com.backend.dto.UserDTOS;

import jakarta.validation.constraints.NotBlank;

public class UserUpdateProfileDTO {
    @NotBlank
    private String name;
    @NotBlank
    private String telephone;
    @NotBlank
    private String avatarUrl;

    public UserUpdateProfileDTO(@NotBlank String name, @NotBlank String telephone, @NotBlank String avatarUrl) {
        this.name = name;
        this.telephone = telephone;
        this.avatarUrl = avatarUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    
}
