package com.example.recipes.repository;

import com.example.recipes.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Репозиторий рецептов. Spring Data JPA сам создаёт реализацию
 * по именам методов — писать SQL вручную не нужно.
 */
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    // Следующий рецепт в порядке карточек (id по убыванию) — ближайший меньший id.
    Optional<Recipe> findFirstByIdLessThanOrderByIdDesc(Long id);

    // Предыдущий рецепт в порядке карточек — ближайший больший id.
    Optional<Recipe> findFirstByIdGreaterThanOrderByIdAsc(Long id);

    // Поиск по названию нужен при заполнении базы, чтобы не создавать дубли.
    Optional<Recipe> findFirstByTitle(String title);
}
