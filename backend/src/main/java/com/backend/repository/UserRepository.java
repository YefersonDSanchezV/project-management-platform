package com.backend.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.backend.entity.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByTokenResetPassword(String token);
    Optional<User> findByEmail(String email);
    
}
