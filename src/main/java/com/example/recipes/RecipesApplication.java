package com.example.recipes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа приложения.
 * Начальные данные создаёт DataInitializer в пакете config.
 */
@SpringBootApplication
public class RecipesApplication {

    // Запускает встроенный Tomcat и всё Spring Boot приложение.
    public static void main(String[] args) {
        SpringApplication.run(RecipesApplication.class, args);
    }
}
