package com.example.recipes.service;

import com.example.recipes.model.AppUser;
import com.example.recipes.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Регистрация и управление пользователями.
 * Проверки при удалении собраны здесь, чтобы контроллер оставался тонким.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";

    private final UserRepository users;
    private final PasswordEncoder encoder;

    // Пароль хешируется перед сохранением; роль нового пользователя всегда USER.
    public void register(String username, String password) {
        if (users.existsByUsername(username)) {
            throw new IllegalStateException("Это имя уже занято");
        }
        users.save(new AppUser(null, username, encoder.encode(password), ROLE_USER));
    }

    public boolean existsByUsername(String username) {
        return users.existsByUsername(username);
    }

    // Список для админки: старые аккаунты сверху, чтобы порядок не прыгал.
    public List<AppUser> findAll() {
        return users.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public long countAdmins() {
        return users.countByRole(ROLE_ADMIN);
    }

    /**
     * Удаляет пользователя, но не даёт остаться без администратора
     * и не позволяет удалить самого себя.
     */
    public String deleteById(Long id, String currentUsername) {
        AppUser user = users.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        if (user.getUsername().equals(currentUsername)) {
            throw new IllegalStateException("Нельзя удалить собственную учётную запись");
        }
        if (ROLE_ADMIN.equals(user.getRole()) && countAdmins() <= 1) {
            throw new IllegalStateException("Нельзя удалить последнего администратора");
        }

        users.delete(user);
        return user.getUsername();
    }
}
