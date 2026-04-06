package com.example.lectureapp.service;

import com.example.lectureapp.dto.ForgotPasswordRequest;
import com.example.lectureapp.dto.RegisterRequest;
import com.example.lectureapp.dto.ResetPasswordRequest;
import com.example.lectureapp.entity.PasswordResetToken;
import com.example.lectureapp.entity.User;
import com.example.lectureapp.repository.PasswordResetTokenRepository;
import com.example.lectureapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordResetTokenRepository tokenRepository;

    @Value("${app.token.expiration}")
    private Long tokenExpirationMs;

    /**
     * Регистрация пользователя + Welcome email
     */
    @Transactional
    public User register(RegisterRequest request) {
        // Проверка дубликатов
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken");
        }

        // Создание пользователя
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword()); // В реальности - BCrypt hash
        user.setEnabled(false); // Активируется через email

        user = userRepository.save(user);

        // Отправить welcome email асинхронно
        emailService.sendWelcomeEmail(user);

        log.info("User registered: {}", user.getEmail());
        return user;
    }

    /**
     * Запрос сброса пароля → email с токеном
     */
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Удалить старые токены
        tokenRepository.deleteByUser(user);

        // Создать новый токен
        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now()
                .plusSeconds(tokenExpirationMs / 1000);

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(expiryDate);
        resetToken.setUsed(false);

        tokenRepository.save(resetToken);

        // Отправить email с токеном
        emailService.sendPasswordResetEmail(user, token);

        log.info("Password reset requested for: {}", user.getEmail());
    }

    /**
     * Сброс пароля по токену
     */
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        // Проверки
        if (resetToken.getUsed()) {
            throw new RuntimeException("Token already used");
        }

        if (resetToken.isExpired()) {
            throw new RuntimeException("Token expired");
        }

        // Обновить пароль
        User user = resetToken.getUser();
        user.setPassword(request.getNewPassword()); // В реальности - BCrypt hash
        userRepository.save(user);

        // Пометить токен как использованный
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        log.info("Password reset successful for: {}", user.getEmail());
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
