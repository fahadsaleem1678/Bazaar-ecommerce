package com.bazaar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application Entry Point for Bazaar E-Commerce Platform
 */
@SpringBootApplication
public class BazaarApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BazaarApplication.class, args);
        System.out.println("==============================================");
        System.out.println("Bazaar E-Commerce Platform is running...");
        System.out.println("API Base URL: http://localhost:8080/api");
        System.out.println("==============================================");
    }
}

