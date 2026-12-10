package com.example.recipes.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Пользователь сайта. Реализует UserDetails, поэтому Spring Security
 * может использовать его напрямую при входе.
 */
@Entity
@Table(name = "app_users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppUser implements UserDetails {

    // Первичный ключ пользователя.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Логин уникален: двух пользователей с одним именем быть не может.
    @Column(nullable = false, unique = true, length = 30)
    private String username;

    // Здесь хранится BCrypt-хеш, а не открытый пароль.
    // @ToString.Exclude не даёт хешу попасть в логи.
    @ToString.Exclude
    @Column(nullable = false)
    private String password;

    // Значение "USER" или "ADMIN"; префикс ROLE_ добавляется ниже.
    @Column(nullable = false, length = 20)
    private String role;

    // Spring Security проверяет права по authority ROLE_USER / ROLE_ADMIN.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    // В проекте нет блокировок и сроков действия аккаунта —
    // все проверки всегда проходят.
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
