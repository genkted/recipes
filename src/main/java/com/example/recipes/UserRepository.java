package com.example.recipes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Доступ к пользователям для входа и регистрации.
 */
public interface UserRepository extends JpaRepository<AppUser, Long> {

    // Нужен UserDetailsService, чтобы загрузить пользователя по логину.
    Optional<AppUser> findByUsername(String username);

    // Проверка при регистрации, чтобы не создать дубль.
    boolean existsByUsername(String username);
}
