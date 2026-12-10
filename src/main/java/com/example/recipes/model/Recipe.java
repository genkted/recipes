package com.example.recipes.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Сущность рецепта. Hibernate создаёт по этому классу таблицу в базе.
 * Lombok (@Data и конструкторы) убирает ручные геттеры и сеттеры.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {

    // Первичный ключ; значение генерирует база при вставке.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @NotBlank и @Size проверяются при @Valid в AdminController.
    // @Column задаёт ограничения уже на уровне таблицы.
    @NotBlank(message = "Введите название")
    @Size(max = 120, message = "Не больше 120 символов")
    @Column(nullable = false, length = 120)
    private String title;

    // Краткое описание для карточки на главной странице.
    @NotBlank(message = "Введите краткое описание")
    @Size(max = 300, message = "Не больше 300 символов")
    @Column(nullable = false, length = 300)
    private String description;

    // Ингредиенты хранятся одной строкой через запятую;
    // view.html разбивает её на список.
    @NotBlank(message = "Перечислите ингредиенты")
    @Size(max = 2000, message = "Слишком длинный список")
    @Column(nullable = false, length = 2000)
    private String ingredients;

    // Шаги — многострочный текст; переносы строк сохраняются на странице.
    @NotBlank(message = "Опишите приготовление")
    @Size(max = 5000, message = "Слишком длинный текст")
    @Column(nullable = false, length = 5000)
    private String steps;
}
