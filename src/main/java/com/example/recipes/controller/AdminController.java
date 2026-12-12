package com.example.recipes.controller;

import com.example.recipes.model.Recipe;
import com.example.recipes.service.RecipeService;
import com.example.recipes.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Админка. Доступна только роли ADMIN (правило в SecurityConfig).
 * Разделы независимы друг от друга: обзор, добавление рецепта,
 * удаление рецептов и удаление пользователей — отдельные страницы.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final RecipeService recipeService;
    private final UserService userService;

    // GET /admin: обзор с количеством данных и ссылками на разделы.
    @GetMapping
    public String index(Model model) {
        model.addAttribute("recipeCount", recipeService.findAllNewestFirst().size());
        model.addAttribute("userCount", userService.findAll().size());
        return "admin/index";
    }

    // GET /admin/recipes: список рецептов; здесь же кнопки удаления.
    @GetMapping("/recipes")
    public String recipes(Model model) {
        model.addAttribute("recipes", recipeService.findAllNewestFirst());
        return "admin/recipes";
    }

    // GET /admin/recipes/new: отдельная страница добавления рецепта.
    // Пустой Recipe нужен, чтобы th:object в форме было к чему привязаться.
    @GetMapping("/recipes/new")
    public String newRecipe(Model model) {
        model.addAttribute("recipe", new Recipe());
        return "admin/recipe-form";
    }

    // POST /admin/recipes: @Valid запускает проверки из Recipe.
    // Ошибки попадают в BindingResult, а не в исключение.
    @PostMapping("/recipes")
    public String save(@Valid @ModelAttribute Recipe recipe, BindingResult result,
                       RedirectAttributes ra) {
        if (result.hasErrors()) {
            // recipe уже лежит в модели с введёнными данными, поэтому не перезаписываем его.
            return "admin/recipe-form";
        }
        recipeService.save(recipe);
        ra.addFlashAttribute("message", "Рецепт «" + recipe.getTitle() + "» сохранён");
        return "redirect:/admin/recipes";
    }

    // POST /admin/recipes/{id}/delete: удаляем рецепт и возвращаемся к списку.
    @PostMapping("/recipes/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        recipeService.deleteById(id);
        ra.addFlashAttribute("message", "Рецепт удалён");
        return "redirect:/admin/recipes";
    }

    // GET /admin/users: список пользователей; здесь же кнопки удаления.
    @GetMapping("/users")
    public String users(Model model, Principal principal) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("adminCount", userService.countAdmins());
        model.addAttribute("currentUsername", principal.getName());
        return "admin/users";
    }

    // POST /admin/users/{id}/delete: удаляем пользователя.
    // Сервис не даст удалить себя или последнего администратора.
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            String username = userService.deleteById(id, principal.getName());
            ra.addFlashAttribute("message", "Пользователь «" + username + "» удалён");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
