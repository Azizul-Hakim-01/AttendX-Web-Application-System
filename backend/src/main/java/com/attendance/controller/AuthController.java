
package com.attendance.controller;

import com.attendance.dto.AuthResponse;
import com.attendance.dto.CurrentUserResponse;
import com.attendance.dto.LoginRequest;
import com.attendance.dto.ForgotPasswordRequest;
import com.attendance.dto.ResetPasswordRequest;
import com.attendance.entity.User;
import com.attendance.security.JwtUtil;
import com.attendance.service.AuthService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://localhost:5174",
        "https://attendance-management-system-pink.vercel.app"
})
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(
            AuthService authService,
            JwtUtil jwtUtil) {

        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    // CURRENT AUTHENTICATED USER
    @GetMapping("/me")
    public CurrentUserResponse getCurrentUser(
            Authentication authentication) {

        return authService.getCurrentUser(
                authentication.getName()
        );
    }

    // LOGIN
    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request) {

        User user = authService.login(request);

        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponse(
                "Login successful",
                token,
                user.getRole().name()
        );
    }

    // REQUEST PASSWORD RESET
    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(
            @RequestBody ForgotPasswordRequest request) {

        authService.forgotPassword(request);

        return Map.of(
                "message",
                "If an account matches the provided details, a password reset link will be sent to its registered email."
        );
    }

    // RESET PASSWORD
    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(
            @RequestBody ResetPasswordRequest request) {

        authService.resetPassword(request);

        return Map.of(
                "message",
                "Your password has been reset successfully."
        );
    }
}
