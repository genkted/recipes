package com.example.recipes.service;

import com.example.recipes.model.Recipe;
import com.example.recipes.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

/**
 * Бизнес-логика рецептов. Контроллеры не работают с репозиторием напрямую:
 * сортировка, поиск соседей и 404 живут здесь.
 */
@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeRepository recipes;

    // Новые рецепты сверху — этот же порядок используется в админке.
    public List<Recipe> findAllNewestFirst() {
        return recipes.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    // Нет рецепта с таким id — отдаём 404, а не пустую страницу.
    public Recipe getById(Long id) {
        return recipes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Recipe save(Recipe recipe) {
        return recipes.save(recipe);
    }

    public void deleteById(Long id) {
        recipes.deleteById(id);
    }

    // Предыдущая карточка в списке (id по убыванию) — ближайший больший id.
    public Optional<Recipe> findPrevious(Long id) {
        return recipes.findFirstByIdGreaterThanOrderByIdAsc(id);
    }

    // Следующая карточка в списке — ближайший меньший id.
    public Optional<Recipe> findNext(Long id) {
        return recipes.findFirstByIdLessThanOrderByIdDesc(id);
    }
}
