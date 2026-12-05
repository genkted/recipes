package com.example.recipes;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Публичные страницы: главная со списком и просмотр одного рецепта.
 * Доступ к /recipe/** требует входа — правило задано в SecurityConfig.
 */
@Controller
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeRepository repo;

    // Главная страница. Сортируем по id по убыванию: новые рецепты сверху.
    @GetMapping("/")
    public String list(Model model) {
        model.addAttribute("recipes", repo.findAll(Sort.by(Sort.Direction.DESC, "id")));
        return "list";
    }

    // Страница одного рецепта + соседи для переключения "предыдущий/следующий".
    @GetMapping("/recipe/{id}")
    public String view(@PathVariable Long id, Model model) {
        // Если рецепта с таким id нет — отдаём 404.
        model.addAttribute("recipe", repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));

        // Порядок как на главной (id по убыванию):
        // "предыдущий" — больший id, "следующий" — меньший.
        repo.findFirstByIdGreaterThanOrderByIdAsc(id).ifPresent(r -> model.addAttribute("prev", r));
        repo.findFirstByIdLessThanOrderByIdDesc(id).ifPresent(r -> model.addAttribute("next", r));
        return "view";
    }
}
