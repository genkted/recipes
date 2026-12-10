package com.example.recipes;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Проверяет, что Spring-контекст собирается: все бины находятся,
 * конфигурация и связи между слоями корректны.
 */
@SpringBootTest
@ActiveProfiles("test")
class RecipesApplicationTests {

    @Test
    void contextLoads() {
    }
}
