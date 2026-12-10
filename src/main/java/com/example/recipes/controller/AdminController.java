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
 * Здесь добавление и удаление рецептов, а также управление пользователями.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final RecipeService recipeService;
    private final UserService userService;

    // GET /admin: форма добавления, список рецептов и список пользователей.
    // Новый Recipe нужен, чтобы th:object в шаблоне было к чему привязаться.
    @GetMapping
    public String list(Model model, Principal principal) {
        fillCommon(model, principal);
        model.addAttribute("recipe", new Recipe());
        return "admin";
    }

    // POST /admin/save: @Valid запускает проверки из Recipe.
    // Ошибки попадают в BindingResult, а не в исключение.
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Recipe recipe, BindingResult result,
                       Model model, RedirectAttributes ra, Principal principal) {
        if (result.hasErrors()) {
            // recipe уже лежит в модели с введёнными данными, поэтому не перезаписываем его.
            fillCommon(model, principal);
            return "admin";
        }
        recipeService.save(recipe);
        // Flash-сообщение переживёт редирект и покажется один раз.
        ra.addFlashAttribute("message", "Рецепт сохранён");
        return "redirect:/admin";
    }

    // POST /admin/delete/{id}: удаляем рецепт и возвращаемся в админку.
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        recipeService.deleteById(id);
        ra.addFlashAttribute("message", "Рецепт удалён");
        return "redirect:/admin";
    }

    // POST /admin/users/delete/{id}: удаляем пользователя.
    // Сервис не даст удалить себя или последнего администратора.
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            String username = userService.deleteById(id, principal.getName());
            ra.addFlashAttribute("message", "Пользователь «" + username + "» удалён");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    // Данные, нужные и при обычном открытии, и при ошибке валидации.
    private void fillCommon(Model model, Principal principal) {
        model.addAttribute("recipes", recipeService.findAllNewestFirst());
        model.addAttribute("users", userService.findAll());
        model.addAttribute("adminCount", userService.countAdmins());
        model.addAttribute("currentUsername", principal.getName());
    }
}
