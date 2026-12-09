package com.attendance.repository;

import com.attendance.entity.PasswordResetToken;
import com.attendance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    void deleteByUser(User user);

    void deleteByUserAndIdNot(User user, Long id);

    void deleteByExpiresAtBefore(LocalDateTime time);
}