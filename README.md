# qa-practice

Учебный проект для освежения навыков автоматизации тестирования.

- **Стенд:** [Automation Exercise](https://automationexercise.com/) — интернет-магазин с UI и публичным API (`/api/...`).
- **Стек:** Java 17, Maven, Selenide, JUnit 5, AssertJ, Allure, REST Assured, Jackson, Git.
- **Формат:** я даю мини-теорию и задание → ты делаешь → я проверяю код и запускаю тесты.

## Как открыть

1. IntelliJ IDEA → **Open** → выбрать `pom.xml` → **Open as Project**.
2. Дождаться загрузки Maven-зависимостей.
3. Проверить: `File → Project Structure → Project SDK` = 17 (`F:\IntelliJ_IDEA\jdk-17.0.12`).
4. Проверить: `Settings → Build, Execution, Deployment → Build Tools → Maven` → Maven home = bundled (внутри IntelliJ).

## Как запускать тесты из терминала

В корне проекта:

```bat
scripts\mvn.cmd test
```

Или из терминала IntelliJ IDEA: `mvn test` (если Maven и JDK 17 прописаны в PATH/настройках IDE).

## Структура

```
src/test/java/ru/practice/
  ui/
    tests/   — UI-тесты (Selenide)
    pages/   — Page Object'ы (появится в модуле 2)
  api/
    tests/   — API-тесты (REST Assured)
    clients/ — API-клиенты
    models/  — модели данных
docs/
  PLAN.md          — план практики по модулям
  lessons/         — задания по шагам
src/test/resources/
  selenide.properties — настройки Selenide (ожидания, скриншоты, размер окна)
```

## Важные настройки

`src/test/resources/selenide.properties` — настройки Selenide (в файле ключи с префиксом `selenide.`):

- `selenide.browser=firefox` — Firefox выбран, потому что Chrome в этой среде нестабильно грузит сайт;
  сменить браузер: `-Dselenide.browser=chrome`;
- `selenide.headless=true` — браузер без окна; `-Dselenide.headless=false` — если хочешь наблюдать;
- `selenide.pageLoadStrategy=eager` — не ждать рекламные скрипты сайта;
- `selenide.browserSize=1920x1080`;
- `selenide.reportsFolder=target/selenide-reports` — сюда падают скриншоты при падении;
- `selenide.screenshots=true`, `selenide.savePageSource=true`.

JDK 17: `F:\IntelliJ_IDEA\jdk-17.0.12`, Maven: `F:\IntelliJ_IDEA\plugins\maven\lib\maven3`
(скрипт `scripts\mvn.cmd` уже прописывает эти пути).

## Прогресс

| Модуль | Статус |
|---|---|
| 1. Окружение и первый UI-тест | 🔄 в работе |
| 2. Selenide глубже: локаторы, ожидания, коллекции | ⏳ |
| 3. Page Object + компоненты + Allure | ⏳ |
| 4. API-тесты: REST Assured, CRUD, модели, схемы | ⏳ |
| 5. Гибрид: API + UI в одном сценарии | ⏳ |
| 6. Параметризация, тестовые данные, стабильность | ⏳ |
| 7. CI (GitHub Actions) и отчёт Allure | ⏳ |
