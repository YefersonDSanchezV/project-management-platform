package com.backend.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.backend.dto.UserDTOS.PasswordUpdateDTO;
import com.backend.dto.UserDTOS.UserLoginDTO;
import com.backend.dto.UserDTOS.UserRegisterDTO;
import com.backend.dto.UserDTOS.UserResponseDTO;
import com.backend.dto.UserDTOS.UserUpdateProfileDTO;
import com.backend.dto.auth.AuthResponse;
import com.backend.entity.entity.User;
import com.backend.entity.enums.RoleEnum;
import com.backend.exception.InvalidCredentialsException;
import com.backend.repository.UserRepository;
import com.backend.security.SecurityService;
import com.backend.security.JwtUtil;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SecurityService securityService;

    @Autowired
    private JwtUtil jwtUtil;

    private UserResponseDTO mapToResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setUserId(user.getUserId().intValue());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRol().name());
        return dto;
    }

    public void registerUser(UserRegisterDTO dto) {

        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("El correo ya está en uso");
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setTelephone(dto.getTelephone());
        user.setAvatar_url(dto.getAvatar_url());

        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        RoleEnum role = RoleEnum.miembro;
        if (dto.getRol() != null) {
            role = RoleEnum.valueOf(dto.getRol().toLowerCase());
        }
        user.setRol(role);

        // Cuenta Bloqueada hasta verificar email
        user.setStatusAccount(false);
        user.setEmailVerified(false);

        // Codigo de Verificacion
        String code = String.valueOf((int) (Math.random() * 900000) + 10000);
        user.setEmailVerificationCode(code);
        user.setEmailVerificationCodeExpiry(LocalDateTime.now().plusMinutes(10));

        user.setDateCreation(LocalDateTime.now());

        userRepository.save(user);

        emailService.sendEmail(
                user.getEmail(),
                "Codigo de verificacion",
                "Tu codigo de verificacion es: " + code + "\nEl codigo expira en 10 minutos.");
    }

    public AuthResponse loginUser(UserLoginDTO dto) {

        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        securityService.checkAccountStatus(user);

        if (user.getPasswordHash() == null ||
                !passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {

            securityService.registerFailedAttempt(user);
            userRepository.save(user);
            throw new InvalidCredentialsException();
        }

        if (!user.getEmailVerified()) {
            throw new RuntimeException("Debes verificar tu correo antes de iniciar sesion");
        }

        securityService.resetFailedAttempts(user);
        user.setLastAccessDate(LocalDateTime.now());

        String accessToken = jwtUtil.generateToken(user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken();

        userRepository.save(user);

        return new AuthResponse(
            mapToResponseDTO(user),
            accessToken,
            refreshToken);
    }

    public void enviarResetPasswordEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        String toke = UUID.randomUUID().toString();
        user.setTokenResetPassword(toke);
        user.setTokenExpiracion(LocalDateTime.now().plusHours(2));
        userRepository.save(user);

        String enlace = "http://tuapp.com/reset-password?token=" + toke;
        String subject = "Restablecimiento de contraseña";
        String body = "Hola " + user.getName() + ",\n\nHaz clic en el siguiente enlace para restablecer tu contraseña: "
                + "\n" + enlace
                + "\n\nEste enlace expirará en 2 horas.\n\nSi no solicitaste este cambio, ignora este correo.";
        emailService.sendEmail(user.getEmail(), subject, body);
    }

    public void updatePassword(PasswordUpdateDTO dto) {
        User user = userRepository.findByTokenResetPassword(dto.getToken())
                .orElseThrow(() -> new RuntimeException("Token inválido"));
        if (user.getTokenExpiracion().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("El token ha expirado");
        }
        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        user.setTokenResetPassword(null);
        user.setTokenExpiracion(null);
        userRepository.save(user);
    }

    public UserResponseDTO updateProfile(Long id, UserUpdateProfileDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        user.setName(dto.getName());
        user.setTelephone(dto.getTelephone());
        user.setAvatar_url(dto.getAvatarUrl());
        userRepository.save(user);
        return mapToResponseDTO(user);
    }

    public void requestAccountRecovery(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        securityService.sendUnlockEmail(user);
        userRepository.save(user);

        String link = "http://your-frontend-domain.com/unlock-account?token="
                + user.getTokenResetPassword();

        emailService.sendEmail(
                user.getEmail(),
                "Recuperación de cuenta",
                "Tu cuenta fue bloqueada por seguridad.\n\n" +
                        "Restablece tu contraseña aquí:\n" + link +
                        "\n\nEste enlace expira en 2 horas.");
    }
}
