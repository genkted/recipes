package com.example.recipes.config;

import com.example.recipes.model.AppUser;
import com.example.recipes.model.Recipe;
import com.example.recipes.repository.RecipeRepository;
import com.example.recipes.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Начальные данные приложения: администратор и примеры рецептов.
 * Выполняется один раз при старте и не создаёт дубликаты.
 */
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RecipeRepository recipes;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Bean
    CommandLineRunner initData() {
        return args -> {
            // Админ для входа в /admin. Пароль сразу хешируется BCrypt.
            if (users.findByUsername("admin").isEmpty()) {
                users.save(new AppUser(null, "admin", encoder.encode("admin123"), "ADMIN"));
            }

            // seed() добавляет рецепт только при отсутствии такого названия,
            // поэтому повторный запуск не создаёт дубликаты.
            seed("Борщ",
                    "Классический русский суп",
                    "Свёкла, капуста, картофель, мясо, лук, морковь, сметана",
                    "1. Сварить бульон — около часа.\n2. Добавить овощи и варить 30 минут.\n3. Подавать со сметаной и зеленью.");
            seed("Оливье",
                    "Праздничный салат",
                    "Картофель, морковь, горошек, колбаса, яйца, майонез",
                    "1. Отварить овощи и яйца.\n2. Нарезать кубиками.\n3. Смешать с майонезом и посолить.");
            seed("Блины",
                    "Тонкие блины на молоке",
                    "Мука, молоко, яйца, сахар, соль",
                    "1. Смешать ингредиенты до однородности.\n2. Жарить на разогретой сковороде по минуте с каждой стороны.\n3. Подавать с маслом, сметаной или вареньем.");
            seed("Щи",
                    "Наваристые щи из свежей капусты",
                    "Капуста, картофель, морковь, лук, говядина, томатная паста, зелень",
                    "1. Сварить мясной бульон.\n2. Добавить картофель и капусту, варить 15 минут.\n3. Обжарить лук с морковью и томатной пастой, добавить в суп.\n4. Дать настояться 10 минут и подавать с зеленью.");
            seed("Сырники",
                    "Нежные сырники из творога",
                    "Творог, яйца, мука, сахар, соль, растительное масло",
                    "1. Смешать творог, яйцо, сахар и щепотку соли.\n2. Добавить муку и замесить мягкое тесто.\n3. Сформировать сырники и обжарить с двух сторон до золотистой корочки.\n4. Подавать со сметаной или вареньем.");
            seed("Куриный суп с лапшой",
                    "Домашний суп на курином бульоне",
                    "Курица, лапша, картофель, морковь, лук, зелень",
                    "1. Сварить курицу до готовности, снимая пену.\n2. Добавить картофель, морковь и лук, варить 15 минут.\n3. Всыпать лапшу и готовить ещё 3 минуты.\n4. Посолить, добавить зелень и дать настояться.");
            seed("Паста карбонара",
                    "Паста с беконом и сливочным соусом",
                    "Спагетти, бекон, яйца, пармезан, чеснок, чёрный перец",
                    "1. Отварить спагетти до готовности.\n2. Обжарить бекон с чесноком.\n3. Смешать яйца с тёртым пармезаном и перцем.\n4. Соединить пасту с беконом и соусом, прогреть минуту и сразу подавать.");
        };
    }

    /**
     * Сохраняет рецепт только если рецепта с таким названием ещё нет.
     */
    private void seed(String title, String description, String ingredients, String steps) {
        if (recipes.findFirstByTitle(title).isEmpty()) {
            recipes.save(new Recipe(null, title, description, ingredients, steps));
        }
    }
}
