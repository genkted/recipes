package com.example.recipes.config;

import com.example.recipes.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Конфигурация Spring Security: доступ к страницам, вход, выход и пароли.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserRepository users;

    // Главная цепочка фильтров безопасности.
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Правила доступа. Порядок важен: более конкретные URL идут выше.
                .authorizeHttpRequests(auth -> auth
                        // Открыто всем: главная, вход, регистрация, стили и страница ошибки.
                        .requestMatchers("/", "/login", "/register", "/style.css", "/favicon.ico", "/error").permitAll()
                        // Админка — только роль ADMIN.
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // Рецепты — только после входа.
                        .requestMatchers("/recipe/**").authenticated()
                        // Всё остальное тоже требует авторизации.
                        .anyRequest().authenticated())
                // 2. Своя страница входа; после успеха — на главную.
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll())
                // 3. Выход только POST — так безопаснее, чем выход по GET-ссылке.
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                // 4. Гостя, открывшего закрытую страницу, отправляем на вход
                //    с пометкой ?required — страница покажет предложение войти.
                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, e) ->
                        response.sendRedirect(request.getContextPath() + "/login?required")));
        return http.build();
    }

    // Spring Security ищет пользователя в нашей БД по имени.
    @Bean
    UserDetailsService userDetailsService() {
        return username -> users.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }

    // BCrypt хранит пароль в виде необратимого хеша с солью.
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
