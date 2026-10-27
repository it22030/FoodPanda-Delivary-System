package com.javatechie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RealtimeNotificationApplication {
    public static void main(String[] args) {
        SpringApplication.run(RealtimeNotificationApplication.class, args);
        System.out.println("\n=========================================");
        System.out.println("🚀 FoodPanda System Started Successfully!");
        System.out.println("=========================================");
        System.out.println("🌐 Server URL: http://localhost:8080");
        System.out.println("🔌 WebSocket: ws://localhost:8080/ws");
        System.out.println("📊 Database: Clever Cloud MySQL (Production)");
        System.out.println("=========================================\n");
    }
}