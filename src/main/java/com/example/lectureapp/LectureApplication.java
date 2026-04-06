package com.example.lectureapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lecture Starter Template
 * Base Spring Boot application for Lectures 18-20
 * 
 * Ready to use for:
 * - Lecture 18: Email Sending
 * - Lecture 19: File Uploading
 * - Lecture 20: External API Integration
 */
@SpringBootApplication
public class LectureApplication {

    public static void main(String[] args) {
        SpringApplication.run(LectureApplication.class, args);
        System.out.println("\n✅ Lecture Starter Template is running!");
        System.out.println("📚 Ready for Lectures 18-20");
        System.out.println("🌐 H2 Console: http://localhost:8080/h2-console");
        System.out.println();
    }
}
