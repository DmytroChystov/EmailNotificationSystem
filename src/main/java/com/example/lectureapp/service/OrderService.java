package com.example.lectureapp.service;

import com.example.lectureapp.dto.OrderRequest;
import com.example.lectureapp.entity.Order;
import com.example.lectureapp.entity.User;
import com.example.lectureapp.repository.OrderRepository;
import com.example.lectureapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    /**
     * Создать заказ + Confirmation email
     */
    @Transactional
    public Order createOrder(OrderRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Создать заказ
        Order order = new Order();
        order.setUser(user);
        order.setProductName(request.getProductName());
        order.setQuantity(request.getQuantity());
        order.setPrice(request.getPrice());
        // totalPrice и status устанавливаются в @PrePersist

        order = orderRepository.save(order);

        // Отправить confirmation email асинхронно
        emailService.sendOrderConfirmationEmail(order);

        log.info("Order created: #{} for user {}", order.getId(), user.getEmail());
        return order;
    }

    /**
     * Получить все заказы пользователя
     */
    public List<Order> getUserOrders(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }
}