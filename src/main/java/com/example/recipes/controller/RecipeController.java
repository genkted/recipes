package com.example.recipes.controller;

import com.example.recipes.service.RecipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Публичные страницы: главная со списком и просмотр одного рецепта.
 * Доступ к /recipe/** требует входа — правило задано в SecurityConfig.
 */
@Controller
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    // Главная страница. Сортируем по id по убыванию: новые рецепты сверху.
    @GetMapping("/")
    public String list(Model model) {
        model.addAttribute("recipes", recipeService.findAllNewestFirst());
        return "list";
    }

    // Страница одного рецепта + соседи для переключения "предыдущий/следующий".
    @GetMapping("/recipe/{id}")
    public String view(@PathVariable Long id, Model model) {
        // Если рецепта с таким id нет — сервис отдаст 404.
        model.addAttribute("recipe", recipeService.getById(id));

        // Порядок как на главной (id по убыванию):
        // "предыдущий" — больший id, "следующий" — меньший.
        recipeService.findPrevious(id).ifPresent(r -> model.addAttribute("prev", r));
        recipeService.findNext(id).ifPresent(r -> model.addAttribute("next", r));
        return "view";
    }
}
