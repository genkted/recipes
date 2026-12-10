package com.example.recipes.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Поля формы регистрации. Отдельный класс не смешивает форму
 * с сущностью AppUser и позволяет удобно показывать ошибки.
 */
@Data
@NoArgsConstructor
public class RegisterForm {

    // Ограничения проверяются аннотацией @Valid в AuthController.
    @NotBlank(message = "Введите имя пользователя")
    @Size(min = 3, max = 30, message = "От 3 до 30 символов")
    private String username;

    @NotBlank(message = "Введите пароль")
    @Size(min = 6, max = 72, message = "От 6 до 72 символов")
    private String password;

    // Проверяется вручную в AuthController: должен совпадать с password.
    @NotBlank(message = "Повторите пароль")
    private String confirmPassword;
}
