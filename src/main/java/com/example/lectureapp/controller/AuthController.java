package com.example.lectureapp.controller;

import com.example.lectureapp.dto.ForgotPasswordRequest;
import com.example.lectureapp.dto.RegisterRequest;
import com.example.lectureapp.dto.ResetPasswordRequest;
import com.example.lectureapp.entity.User;
import com.example.lectureapp.service.EmailService;
import com.example.lectureapp.service.EmailVerificationService;
import com.example.lectureapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication endpoints
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final EmailVerificationService verificationService;


    /**
     * Регистрация + Welcome Email
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {

        User user = userService.register(request);

        // ❗ обязательно выключаем пользователя
        user.setEnabled(false);

        // ❗ создаём токен
        String token = verificationService.createToken(user);

        String verifyLink = "http://localhost:8080/api/auth/verify?token=" + token;



        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered! Verify your email: " + verifyLink);
    }

    // 🔹 Подтверждение email
    @GetMapping("/verify")
    public String verify(@RequestParam String token) {
        verificationService.verify(token);
        return "Email verified successfully!";
    }

    // 🔹 Повторная отправка
    @PostMapping("/resend-verify")
    public String resend(@RequestParam String email) {
        User user = userService.findByEmail(email);

        String token = verificationService.createToken(user);

        return "New link: http://localhost:8080/api/auth/verify?token=" + token;

    }
    /**
     * Запрос сброса пароля → Email с токеном
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        userService.forgotPassword(request);

        return ResponseEntity.ok(
                "Password reset email sent to: " + request.getEmail()
        );
    }

    /**
     * Сброс пароля по токену
     */
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        userService.resetPassword(request);

        return ResponseEntity.ok("Password reset successfully!");
    }
}
