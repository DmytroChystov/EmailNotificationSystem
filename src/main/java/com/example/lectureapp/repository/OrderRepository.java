package com.example.lectureapp.repository;

import com.example.lectureapp.entity.Order;
import com.example.lectureapp.entity.OrderStatus;
import com.example.lectureapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Найти все заказы пользователя
     */
    List<Order> findByUserOrderByCreatedAtDesc(User user);

    /**
     * Найти заказы по статусу
     */
    List<Order> findByStatus(OrderStatus status);
}