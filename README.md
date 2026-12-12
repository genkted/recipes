# Рецепты

Минималистичный сайт рецептов на Spring Boot: каталог рецептов, просмотр после входа, регистрация и отдельная админка с управлением рецептами и пользователями.

## Стек

- Java 17+
- Spring Boot 3.5
- Spring Web, Spring Data JPA, Thymeleaf
- Spring Security (вход и роли)
- H2 (файловая база)
- Lombok

## Запуск

Через Maven Wrapper (Maven скачается автоматически):

```bash
./mvnw spring-boot:run
```

Если Maven установлен глобально, подойдёт и `mvn spring-boot:run`.

Сайт: http://localhost:8080

Тесты:

```bash
./mvnw test
```

## Доступ

- Регистрация: `/register`
- Вход: `/login`
- Админка: `/admin` — только для роли `ADMIN`
- Админ по умолчанию: `admin` / `admin123`

Админка разделена на отдельные страницы:

- `/admin/recipes/new` — добавить рецепт
- `/admin/recipes` — удалить рецепт
- `/admin/users` — удалить пользователя

Удалить собственную учётную запись или последнего администратора нельзя.

Пароль администратора задаётся в `config/DataInitializer.java` при первом запуске. Для реального использования его нужно сменить.

## Структура

```
src/main/java/com/example/recipes
├── RecipesApplication.java      — точка входа
├── config
│   ├── DataInitializer.java     — админ и примеры рецептов при старте
│   └── SecurityConfig.java      — доступ, вход, выход, BCrypt
├── controller
│   ├── AdminController.java     — рецепты и пользователи в админке
│   ├── AuthController.java      — вход и регистрация
│   └── RecipeController.java    — главная и страница рецепта
├── model
│   ├── AppUser.java             — пользователь (UserDetails)
│   ├── Recipe.java              — рецепт
│   └── RegisterForm.java        — форма регистрации
├── repository
│   ├── RecipeRepository.java
│   └── UserRepository.java
└── service
    ├── RecipeService.java       — сортировка, поиск соседей, 404
    └── UserService.java         — регистрация и удаление пользователей

src/main/resources
├── templates                    — Thymeleaf-шаблоны
├── static/style.css             — общие стили
└── application.properties       — настройки H2 и JPA
```

## Данные

База H2 хранится в `./data` и не попадает в репозиторий. При первом запуске создаются администратор и несколько примеров рецептов. Чтобы сбросить данные, остановите приложение и удалите папку `data`.
