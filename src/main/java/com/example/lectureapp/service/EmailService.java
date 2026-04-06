package com.example.lectureapp.service;

import com.example.lectureapp.entity.Order;
import com.example.lectureapp.entity.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.UnsupportedEncodingException;
import java.util.concurrent.CompletableFuture;

/**
 * Сервис для отправки email
 * Все методы асинхронные для улучшения производительности
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Value("${app.mail.from-name}")
    private String fromName;

    @Value("${app.base-url}")
    private String baseUrl;

    public void sendVerificationEmail(String to, String verifyLink) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Verify your email");
        message.setText("Click the link to verify: " + verifyLink);

        mailSender.send(message);
    }
    /**
     * Welcome Email при регистрации
     */
    @Async("emailTaskExecutor")
    public CompletableFuture<Void> sendWelcomeEmail(User user) {
        log.info("Sending welcome email to {}", user.getEmail());

        try {
            Context context = new Context();
            context.setVariable("username", user.getUsername());
            context.setVariable("email", user.getEmail());
            context.setVariable("baseUrl", baseUrl);

            String htmlContent = templateEngine.process("email/welcome", context);

            sendHtmlEmail(
                    user.getEmail(),
                    "Welcome to Email System! 🎉",
                    htmlContent
            );

            log.info("✅ Welcome email sent to {}", user.getEmail());
            return CompletableFuture.completedFuture(null);

        } catch (Exception e) {
            log.error("❌ Failed to send welcome email to {}", user.getEmail(), e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Password Reset Email с токеном
     */
    @Async("emailTaskExecutor")
    public CompletableFuture<Void> sendPasswordResetEmail(User user, String token) {
        log.info("Sending password reset email to {}", user.getEmail());

        try {
            String resetUrl = baseUrl + "/api/auth/reset-password?token=" + token;

            Context context = new Context();
            context.setVariable("username", user.getUsername());
            context.setVariable("resetUrl", resetUrl);
            context.setVariable("expiryHours", 1);

            String htmlContent = templateEngine.process("email/password-reset", context);

            sendHtmlEmail(
                    user.getEmail(),
                    "Password Reset Request 🔐",
                    htmlContent
            );

            log.info("✅ Password reset email sent to {}", user.getEmail());
            return CompletableFuture.completedFuture(null);

        } catch (Exception e) {
            log.error("❌ Failed to send password reset email to {}", user.getEmail(), e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Order Confirmation Email
     */
    @Async("emailTaskExecutor")
    public CompletableFuture<Void> sendOrderConfirmationEmail(Order order) {
        log.info("Sending order confirmation email for order #{}", order.getId());

        try {
            Context context = new Context();
            context.setVariable("username", order.getUser().getUsername());
            context.setVariable("orderId", order.getId());
            context.setVariable("productName", order.getProductName());
            context.setVariable("quantity", order.getQuantity());
            context.setVariable("price", order.getPrice());
            context.setVariable("totalPrice", order.getTotalPrice());
            context.setVariable("orderDate", order.getCreatedAt());
            context.setVariable("baseUrl", baseUrl);

            String htmlContent = templateEngine.process("email/order-confirmation", context);

            sendHtmlEmail(
                    order.getUser().getEmail(),
                    "Order Confirmation #" + order.getId() + " 📦",
                    htmlContent
            );

            log.info("✅ Order confirmation email sent for order #{}", order.getId());
            return CompletableFuture.completedFuture(null);

        } catch (Exception e) {
            log.error("❌ Failed to send order confirmation email for order #{}",
                    order.getId(), e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Newsletter Email (массовая рассылка)
     */
    @Async("emailTaskExecutor")
    public CompletableFuture<Void> sendNewsletterEmail(User user, String subject,
                                                       String content) {
        log.info("Sending newsletter to {}", user.getEmail());

        try {
            Context context = new Context();
            context.setVariable("username", user.getUsername());
            context.setVariable("content", content);
            context.setVariable("baseUrl", baseUrl);

            String htmlContent = templateEngine.process("email/newsletter", context);

            sendHtmlEmail(user.getEmail(), subject, htmlContent);

            log.info("✅ Newsletter sent to {}", user.getEmail());
            return CompletableFuture.completedFuture(null);

        } catch (Exception e) {
            log.error("❌ Failed to send newsletter to {}", user.getEmail(), e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Вспомогательный метод для отправки HTML email
     */
    private void sendHtmlEmail(String to, String subject, String htmlContent)
            throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        try {
            helper.setFrom(fromEmail, fromName);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);

        mailSender.send(message);
    }
}
