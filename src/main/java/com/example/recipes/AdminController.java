package com.example.recipes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Админка. Доступна только роли ADMIN (правило в SecurityConfig).
 * Здесь добавление и удаление рецептов.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final RecipeRepository repo;

    // GET /admin: форма добавления и список рецептов.
    // Новый Recipe нужен, чтобы th:object в шаблоне было к чему привязаться.
    @GetMapping
    public String list(Model model) {
        model.addAttribute("recipes", repo.findAll(Sort.by(Sort.Direction.DESC, "id")));
        model.addAttribute("recipe", new Recipe());
        return "admin/list";
    }

    // POST /admin/save: @Valid запускает проверки из Recipe.
    // Ошибки попадают в BindingResult, а не в исключение.
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Recipe recipe, BindingResult result,
                       Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            // Список нужен и при ошибке, иначе шаблон не сможет его отрисовать.
            model.addAttribute("recipes", repo.findAll(Sort.by(Sort.Direction.DESC, "id")));
            return "admin/list";
        }
        repo.save(recipe);
        // Flash-сообщение переживёт редирект и покажется один раз.
        ra.addFlashAttribute("message", "Рецепт сохранён");
        return "redirect:/admin";
    }

    // POST /admin/delete/{id}: удаляем рецепт и возвращаемся в админку.
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        repo.deleteById(id);
        ra.addFlashAttribute("message", "Рецепт удалён");
        return "redirect:/admin";
    }
}
