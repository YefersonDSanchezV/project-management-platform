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
import com.backend.entity.User;
import com.backend.entity.enums.RoleEnum;
import com.backend.exception.*;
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

    @org.springframework.beans.factory.annotation.Value("${application.frontend.url}")
    private String frontendUrl;

    private UserResponseDTO mapToResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setUserId(user.getUserId().intValue());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        return dto;
    }

    public void registerUser(UserRegisterDTO dto) {

        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new EmailAlreadyInUseException("El correo ya está en uso");
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setTelephone(dto.getTelephone());
        user.setAvatarUrl(dto.getAvatar_url());

        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        RoleEnum role = RoleEnum.MEMBER;
        if (dto.getRol() != null) {
            role = RoleEnum.valueOf(dto.getRol().toUpperCase());
        }
        user.setRole(role);

        // Cuenta Bloqueada hasta verificar email
        user.setIsAccountEnabled(false);
        user.setEmailVerified(false);

        // Codigo de Verificacion
        String code = String.valueOf((int) (Math.random() * 900000) + 10000);
        user.setEmailVerificationCode(code);
        user.setEmailVerificationCodeExpiry(LocalDateTime.now().plusMinutes(10));

        user.setCreatedAt(LocalDateTime.now());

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
            throw new InvalidCredentialsException();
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

    public void sendResetPasswordEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));
        String token = UUID.randomUUID().toString();
        user.setResetPasswordToken(token);
        user.setResetPasswordTokenExpiry(LocalDateTime.now().plusHours(2));
        userRepository.save(user);

        String link = frontendUrl + "/reset-password?token=" + token;
        String subject = "Restablecimiento de contraseña";
        String body = "Hola " + user.getName() + ",\n\nHaz clic en el siguiente enlace para restablecer tu contraseña: "
                + "\n" + link
                + "\n\nEste enlace expirará en 2 horas.\n\nSi no solicitaste este cambio, ignora este correo.";
        emailService.sendEmail(user.getEmail(), subject, body);
    }

    public void updatePassword(PasswordUpdateDTO dto) {
        User user = userRepository.findByResetPasswordToken(dto.getToken())
                .orElseThrow(() -> new InvalidTokenException("Token inválido"));
        if (user.getResetPasswordTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException("El token ha expirado");
        }
        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        user.setResetPasswordToken(null);
        user.setResetPasswordTokenExpiry(null);
        userRepository.save(user);
    }

    public UserResponseDTO updateProfile(Long id, UserUpdateProfileDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));
        user.setName(dto.getName());
        user.setTelephone(dto.getTelephone());
        user.setAvatarUrl(dto.getAvatarUrl());
        userRepository.save(user);
        return mapToResponseDTO(user);
    }

    public void verifyEmail(com.backend.dto.EmailDTOS.EmailVerificationDTO dto) {
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

        if (user.getEmailVerificationCodeExpiry() == null || user.getEmailVerificationCodeExpiry().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException("El codigo de verificacion ha expirado");
        }

        if (user.getEmailVerificationCode() == null || !user.getEmailVerificationCode().equals(dto.getCode())) {
            throw new InvalidTokenException("Codigo de verificacion invalido");
        }

        user.setEmailVerified(true);
        user.setIsAccountEnabled(true);
        user.setEmailVerificationCode(null);
        user.setEmailVerificationCodeExpiry(null);

        userRepository.save(user);
    }

    public void requestAccountRecovery(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

        securityService.sendUnlockEmail(user);
        userRepository.save(user);

        String link = frontendUrl + "/unlock-account?token="
                + user.getResetPasswordToken();

        emailService.sendEmail(
                user.getEmail(),
                "Recuperación de cuenta",
                "Tu cuenta fue bloqueada por seguridad.\n\n" +
                        "Restablece tu contraseña aquí:\n" + link +
                        "\n\nEste enlace expira en 2 horas.");
    }
}
