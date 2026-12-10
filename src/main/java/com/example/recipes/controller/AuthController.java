package com.example.recipes.controller;

import com.example.recipes.model.RegisterForm;
import com.example.recipes.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

/**
 * Регистрация и страница входа.
 * Проверку логина и пароля выполняет Spring Security, а не этот контроллер.
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    // GET /login: отдаём свою страницу.
    // POST /login обрабатывает фильтр Spring Security.
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // GET /register: пустая форма для нового пользователя.
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    // POST /register: @Valid проверяет аннотации, дальше — ручные проверки.
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result) {
        // Обрезаем пробелы, чтобы " admin " и "admin" не считались разными именами.
        String username = form.getUsername() == null ? "" : form.getUsername().trim();
        form.setUsername(username);

        // Пароль и подтверждение должны совпадать.
        if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Пароли не совпадают");
        }
        // Имя должно быть уникальным; в таблице также стоит unique.
        if (!username.isBlank() && userService.existsByUsername(username)) {
            result.rejectValue("username", "exists", "Это имя уже занято");
        }
        // Есть ошибки — возвращаем форму с сообщениями и введёнными данными.
        if (result.hasErrors()) {
            return "register";
        }

        // Хеширование пароля и роль USER — внутри сервиса.
        userService.register(username, form.getPassword());
        return "redirect:/login?registered";
    }
}
