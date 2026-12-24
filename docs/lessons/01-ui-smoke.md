# Занятие 1. Первый UI-тест на Selenide

## Мини-теория

Selenide — обёртка над Selenium, которая сама:
- открывает/закрывает браузер (по умолчанию Chrome);
- ждёт, пока элемент станет видимым/кликабельным (до 4 секунд);
- делает скриншот при падении теста.

Основные методы:

```java
open("https://automationexercise.com/");       // открыть страницу
$("css-селектор")                               // один элемент (SelenideElement)
$$("css-селектор")                              // коллекция элементов
$(byText("Текст"))                              // поиск по тексту
$(By.xpath("//..."))                            // XPath
title()                                         // заголовок вкладки
url()                                           // текущий URL
```

Условия (проверки с автоматическим ожиданием):

```java
element.shouldBe(visible);          // видим
element.shouldBe(hidden);
element.shouldHave(text("Текст"));  // содержит текст
element.shouldHave(exactText("Текст"));
element.shouldHave(attribute("href", "/products"));
element.shouldNot(exist);
```

Действия:

```java
element.click();
element.setValue("текст");          // очистить и ввести
element.sendKeys("текст");          // просто ввести
element.hover();
```

Важно: **никаких `Thread.sleep`** — Selenide сам ждёт нужного состояния.
Для сложных проверок используй AssertJ (`assertThat(...)`).

## Полезно знать

- Настройки Selenide лежат в `src/test/resources/selenide.properties`. Там уже включены:
  `browser=firefox`, `headless=true` (Firefox без окна — в этой среде так стабильнее всего),
  `pageLoadStrategy=eager` (чтобы тесты не ждали бесконечно рекламные скрипты),
  размер окна 1920x1080, скриншоты и сохранение page source при падении.
- Хочешь посмотреть тест в окне браузера — запусти с `-Dselenide.headless=false`.
  Сменить браузер: `-Dselenide.browser=chrome` (Chrome на этом сайте может зависать — это особенность среды, не твоего кода).
- Скриншоты и дампы при падении складываются в `target/selenide-reports`.
- Сайт может иногда отвечать медленно: если тест упал по таймауту загрузки —
  запусти его ещё раз, прежде чем искать ошибку в коде.

## Задание

Создай файл `src/test/java/ru/practice/ui/tests/HomeSmokeTest.java`
(пакет `ru.practice.ui.tests`) и напиши в нём два теста JUnit 5.

### Тест 1. `homePageLoads`

1. Открой `https://automationexercise.com/`.
2. Проверь, что заголовок страницы равен `Automation Exercise`.
3. Проверь, что виден логотип (подсказка: `.logo img`).
4. Проверь, что в меню навигации (`.shop-menu a`) видны пункты:
   `Home`, `Products`, `Cart`, `Signup / Login`.

### Тест 2. `openProductsPage`

1. Открой `https://automationexercise.com/`.
2. Кликни по пункту меню `Products`.
3. Проверь, что URL заканчивается на `/products`.
4. Проверь, что заголовок `All Products` виден.
5. Проверь, что на странице есть хотя бы один товар (подсказка: `.features_items .product-image-wrapper`).

## Требования к коду

- Никаких `Thread.sleep`, `WebDriver`, `driver.findElement(...)` — только Selenide.
- Проверки через `shouldBe(visible)`, `shouldHave(text(...))` и AssertJ там, где нужен `String`.
- Имена методов и переменных — осмысленные, на английском.
- Импорты статические: `open`, `$`, `$$`, условия из `Condition`.

## Как проверить

В терминале из корня проекта:

```bat
scripts\mvn.cmd test
```

Или просто **Run** на классе `HomeSmokeTest` в IntelliJ.

Ожидание: `Tests run: 2, Failures: 0, Errors: 0`.

## Что сдать

Напиши «готово» — я проверю код, запущу тесты и дам замечания.
Если что-то непонятно или тест падает — присылай текст ошибки, разберём.
