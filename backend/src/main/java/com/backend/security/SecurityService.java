package com.backend.security;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.backend.entity.entity.User;

@Service
public class SecurityService {

    private static final int MAX_FAILED_ATTEMPTS = 3;

    // VALIDACIONES
    public void checkAccountStatus(User user){
        if(!user.getStatusAccount()){
            throw new RuntimeException("La cuenta está deshabilitada");
        }

        if(isLocked(user)){
            throw new RuntimeException("La cuenta está bloqueada debido a múltiples intentos fallidos. Inténtelo de nuevo más tarde.");
        }
    }

    public boolean isLocked(User user){
        return user.getLockTime() != null;
    }

    // MANEJO DE INTENTOS
    public void registerFailedAttempt(User user){
        int attempts = user.getFailedAttempts() +1;
        user.setFailedAttempts(attempts);

        if(attempts >= MAX_FAILED_ATTEMPTS){
            lockAccount(user);
        }
    }

    public void resetFailedAttempts(User user){
        user.setFailedAttempts(0);
        user.setLockTime(null);
    }

    // BLOQUEO
    private void lockAccount(User user){
        user.setLockTime(LocalDateTime.now());
    }

    public void sendUnlockEmail(User user){
        String Token = UUID.randomUUID().toString();
        user.setTokenResetPassword(Token);
        user.setTokenExpiracion(LocalDateTime.now().plusHours(2));
    }

    public void unlockAccount(User user){
        user.setFailedAttempts(0);
        user.setLockTime(null);
        user.setTokenResetPassword(null);
        user.setTokenExpiracion(null);
    }
}
