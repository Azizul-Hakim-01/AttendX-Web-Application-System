
package com.attendance.service;

import com.attendance.dto.ForgotPasswordRequest;
import com.attendance.dto.ResetPasswordRequest;
import com.attendance.dto.CurrentUserResponse;
import com.attendance.dto.LoginRequest;
import com.attendance.dto.RegisterRequest;
import com.attendance.entity.Faculty;
import com.attendance.entity.PasswordResetToken;
import com.attendance.entity.Student;
import com.attendance.entity.User;
import com.attendance.enums.Role;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.repository.FacultyRepository;
import com.attendance.repository.PasswordResetTokenRepository;
import com.attendance.repository.StudentRepository;
import com.attendance.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    private static final int TOKEN_EXPIRY_MINUTES = 3;

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${app.frontend.base-url:http://localhost:5173}")
    private String frontendBaseUrl;

    public AuthService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            FacultyRepository facultyRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public User register(RegisterRequest request) {

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail().trim().toLowerCase(Locale.ROOT));
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        return userRepository.save(user);
    }

    public User login(LoginRequest request) {

        String email = request.getEmail().trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmailAndActiveTrue(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Invalid email or password."));

        String storedPassword = user.getPassword();
        String enteredPassword = request.getPassword();

        boolean validPassword;

        if (storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$")) {

            validPassword = passwordEncoder.matches(
                    enteredPassword, storedPassword);

        } else {
            // One-time migration for the existing Admin account.
            validPassword = user.getRole() == Role.ADMIN
                    && storedPassword.equals(enteredPassword);

            if (validPassword) {
                user.setPassword(
                        passwordEncoder.encode(enteredPassword));
                userRepository.save(user);
            }
        }

        if (!validPassword) {
            throw new RuntimeException(
                    "Invalid email or password.");
        }

        return user;
    }

    // REQUEST PASSWORD RESET
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {

        String email = normalize(request.getEmail());

        String roleValue = request.getRole();

        if (email == null || roleValue == null
                || roleValue.isBlank()) {
            return;
        }

        Role role;

        try {
            role = Role.valueOf(
                    roleValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return;
        }

        // Admin password reset is not supported.
        if (role != Role.STUDENT && role != Role.FACULTY) {
            return;
        }

        // Verify that the email belongs to the selected profile type.
        if (role == Role.STUDENT
                && studentRepository.findByEmailAndDeletedFalse(email).isEmpty()) {
            return;
        }

        if (role == Role.FACULTY
                && facultyRepository.findByEmailAndDeletedFalse(email).isEmpty()) {
            return;
        }

        Optional<User> optionalUser =
                userRepository.findByEmailAndActiveTrue(email);

        if (optionalUser.isEmpty()) {
            return;
        }

        User user = optionalUser.get();

        if (user.getRole() != role) {
            return;
        }

        // Generate a secure random token.
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Store only the SHA-256 hash.
        String tokenHash = hashToken(rawToken);

        LocalDateTime now = LocalDateTime.now();

        // Invalidate previous reset links for this user.
        passwordResetTokenRepository.deleteByUser(user);

        PasswordResetToken resetToken = new PasswordResetToken();

        resetToken.setUser(user);
        resetToken.setTokenHash(tokenHash);
        resetToken.setCreatedAt(now);
        resetToken.setExpiresAt(
                now.plusMinutes(TOKEN_EXPIRY_MINUTES));
        resetToken.setUsed(false);

        passwordResetTokenRepository.save(resetToken);

        String baseUrl = frontendBaseUrl.replaceAll("/+$", "");

        String resetUrl = baseUrl
                + "/reset-password?token="
                + rawToken;

        // Send the reset link to the registered email.
        emailService.sendPasswordResetEmail(
                user.getEmail(),
                user.getName(),
                resetUrl
        );
    }

    // RESET PASSWORD
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {

        if (request.getToken() == null
                || request.getToken().isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid or expired password reset link.");
        }

        if (request.getNewPassword() == null
                || request.getNewPassword().length() < 8) {
            throw new IllegalArgumentException(
                    "New password must contain at least 8 characters.");
        }

        String tokenHash = hashToken(request.getToken());

        PasswordResetToken resetToken =
                passwordResetTokenRepository
                        .findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid or expired password reset link."));

        if (resetToken.isUsed()
                || !resetToken.getExpiresAt().isAfter(
                        LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "This password reset link has expired or has already been used.");
        }

        User user = resetToken.getUser();

        if (!user.isActive()) {
             throw new IllegalArgumentException(
                   "This account is inactive. Password reset is not allowed.");
        }

        user.setPassword(
                passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);

        // Mark this token as permanently used.
        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        // Delete other outstanding reset links.
        passwordResetTokenRepository.deleteByUserAndIdNot(
                user, resetToken.getId());
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Unable to process password reset token.", e);
        }
    }

    public CurrentUserResponse getCurrentUser(String email) {

        User user = userRepository.findByEmailAndActiveTrue(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated user not found."));

        return new CurrentUserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    private String normalize(String value) {
        return value == null ? null :
                value.trim().toLowerCase(Locale.ROOT);
    }
}
