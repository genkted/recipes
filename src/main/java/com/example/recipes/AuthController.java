package com.example.recipes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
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

    private final UserRepository users;
    private final PasswordEncoder encoder;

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
        if (!username.isBlank() && users.existsByUsername(username)) {
            result.rejectValue("username", "exists", "Это имя уже занято");
        }
        // Есть ошибки — возвращаем форму с сообщениями и введёнными данными.
        if (result.hasErrors()) {
            return "register";
        }

        // Пароль хешируется перед сохранением; роль всегда USER.
        users.save(new AppUser(null, username, encoder.encode(form.getPassword()), "USER"));
        return "redirect:/login?registered";
    }
}
