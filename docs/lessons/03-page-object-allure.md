# Занятие 3. Page Object, компоненты и Allure

Цель: разложить UI-тесты по слоям (страницы + компоненты), чтобы тест читался как сценарий,
и получить наглядный Allure-отчёт с шагами и скриншотами.

> Что я уже подготовил в проекте:
> - `pom.xml`: добавлены зависимость `allure-selenide` (шаги Selenide + скриншоты в отчёте)
>   и плагин `allure-maven` (команды `allure:serve` / `allure:report`);
> - `src/test/resources/selenide.properties`: добавлен `selenide.baseUrl=https://automationexercise.com`
>   — теперь можно писать `open("/products")` вместо полного URL;
> - в README — раздел «Allure-отчёт».
>
> Если сайт снова отдаёт 520 (см. `target\selenide-reports\*.html`), просто перезапусти тест через минуту.

## Мини-теория

### Зачем Page Object

Сейчас селекторы и ожидания размазаны по тестам. Если сайт поменяет вёрстку, придётся править
каждый тест. Page Object прячет разметку за методами:

- **поля** — локаторы (`$`, `$$`), `private final`;
- **методы** — действия и проверки: `search(...)`, `shouldHaveTitle(...)`;
- **тест** — только сценарий: `products.search("Blue").shouldHaveTitle("SEARCHED PRODUCTS")`.

Правила:
- в тесте нет `$`, `$$`, `open`, селекторов — только вызовы методов страниц/компонентов;
- метод-действие возвращает `this` (для цепочки) или следующую страницу (`goToCart()` → `CartPage`);
- проверка живёт в методе `should...` и использует условия Selenide, а не `if`/`assert`.

### Композиция вместо наследования

Не обязательно делать `BasePage` с кучей общих методов. Обычно лучше **композиция**:

```java
public class ProductsPage {
    private final Header header = new Header();   // шапка сайта — отдельный компонент
    ...
}
```

Компоненты:
- **Header** — шапка с логотипом и ссылками;
- **ProductCard** — карточка товара на странице;
- **CartRow** — строка товара в корзине.

Компонент получает свой корневой элемент через конструктор и ищет всё **внутри** него:

```java
public class ProductCard {
    private final SelenideElement root;

    public ProductCard(SelenideElement root) {
        this.root = root;
    }

    public String price() {
        return root.$(".productinfo h2").getText();   // только внутри карточки
    }
}
```

Страница создаёт компонент из найденной карточки: `new ProductCard(cards.findBy(text(name)))`.

### `baseUrl`

В `selenide.properties` теперь `selenide.baseUrl=https://automationexercise.com`.
Поэтому `open("/products")` открывает `https://automationexercise.com/products`,
а `open("/")` — главную.

### Allure: аннотации

```java
@Epic("UI")
@Feature("Товары и корзина")
@Owner("yaregtlt")
class ProductsAndCartTest extends BaseUiTest {
    @Test
    @Story("Поиск товаров")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Поиск 'Blue' возвращает только товары с Blue в названии")
    void searchProducts() { ... }
}
```

- `@Epic` → `@Feature` → `@Story` — иерархия тестов в отчёте;
- `@Severity` — важность (`BLOCKER`, `CRITICAL`, `NORMAL`, `MINOR`, `TRIVIAL`);
- `@DisplayName` — читаемое имя теста;
- `@Owner` — ответственный;
- `@Step("Найти товары по запросу «{query}»")` на методах страниц и компонентов — в отчёте
  появляется шаг с подставленными параметрами. Подстановка `{query}` работает, потому что в
  `maven-compiler-plugin` включён `<parameters>true</parameters>`.
  Шаги работают благодаря `aspectjweaver` в `argLine` у surefire — он уже настроен.

### Allure: шаги Selenide и скриншоты при падении

`BaseUiTest` один раз подключает слушатель `AllureSelenide`:

```java
static {
    SelenideLogger.addListener("allure", new AllureSelenide()
            .screenshots(true)
            .savePageSource(true));
}
```

- каждое действие Selenide (`open`, `setValue`, `click`, проверки) попадает в отчёт как вложенный шаг;
- при падении к упавшему шагу прикрепляются скриншот и page source;
- `static`-блок выполнится один раз при загрузке класса, поэтому слушатель не задублируется.

### Как смотреть отчёт

```bat
scripts\mvn.cmd test
scripts\mvn.cmd allure:serve
```

В логе появится адрес вроде `http://127.0.0.1:62457` — обычно браузер открывается сам.
Остановить сервер — `Ctrl+C`. Либо собрать статический отчёт: `scripts\mvn.cmd allure:report`
→ `target\site\allure-maven-plugin\index.html`.

## Задание

Создай классы (следи, чтобы пакет совпадал с папкой — в IntelliJ создавай через `New → Java Class`
в нужном пакете).

### 1. `ru.practice.ui.tests.BaseUiTest`

Файл: `src/test/java/ru/practice/ui/tests/BaseUiTest.java`. Полный код:

```java
package ru.practice.ui.tests;

import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.BeforeEach;

import static com.codeborne.selenide.Selenide.cookies;
import static com.codeborne.selenide.Selenide.open;

abstract class BaseUiTest {
    static {
        SelenideLogger.addListener("allure", new AllureSelenide()
                .screenshots(true)
                .savePageSource(true));
    }

    @BeforeEach
    void openSiteWithCleanCookies() {
        open("/");
        cookies().clear();
    }
}
```

После этого `@BeforeEach` из `ProductsAndCartTest` нужно **удалить** — очистка кук теперь в базовом классе.

### 2. Компонент `Header`

Файл: `src/test/java/ru/practice/ui/components/Header.java`.

- поля: `logo` → `.logo img`, `productsLink` → `.shop-menu a[href='/products']`;
- метод `@Step("Проверить, что шапка сайта отображается") public Header shouldBeVisible()` —
  проверяет оба элемента на `visible` и возвращает `this`.

### 3. Компонент `ProductCard`

Файл: `src/test/java/ru/practice/ui/components/ProductCard.java`.

- конструктор `ProductCard(SelenideElement root)`;
- `@Step("Прочитать цену товара") public String price()` → `root.$(".productinfo h2").getText()`;
- `@Step("Добавить товар в корзину") public void addToCart()`:
  ```java
  root.scrollTo();
  root.hover();
  root.$(".product-overlay").shouldBe(visible);
  root.$(".product-overlay .add-to-cart").click();
  ```
  (`scrollTo()` — на случай, если карточка не в зоне видимости.)

### 4. Компонент `CartRow`

Файл: `src/test/java/ru/practice/ui/components/CartRow.java`.

- конструктор `CartRow(SelenideElement root)`;
- `@Step("Проверить товар в корзине: {title}, цена {price}, количество {quantity}, сумма {total}")`  
  `public CartRow shouldHaveItem(String title, String price, String quantity, String total)`:
  - `root.shouldBe(visible)`;
  - `.cart_description h4 a` → `exactText(title)`;
  - `.cart_price p` → `exactText(price)`;
  - `.cart_quantity button` → `exactText(quantity)`;
  - `.cart_total .cart_total_price` → `exactText(total)`;
  - вернуть `this`.
- `@Step("Удалить товар из корзины") public void remove()` → `root.$(".cart_delete a").click()`.

### 5. `ProductsPage`

Файл: `src/test/java/ru/practice/ui/pages/ProductsPage.java`.

Поля:
- `Header header = new Header()`;
- `searchInput` → `#search_product`;
- `searchButton` → `#submit_search`;
- `title` → `h2.title`;
- `cards` → `$$(".features_items .product-image-wrapper")`;
- `names` → `$$(".productinfo p")`;
- `cartModal` → `#cartModal`.

Методы (все с `@Step`, кроме `card`):
- `ProductsPage open()` — `Selenide.open("/products")`, `header.shouldBeVisible()`, вернуть `this`;
- `ProductsPage search(String query)` — `searchInput.shouldBe(visible).setValue(query)`, клик по `searchButton`, вернуть `this`;
- `ProductsPage shouldHaveTitle(String expected)` — `title.shouldBe(visible).shouldHave(exactText(expected))`, вернуть `this`;
- `ProductsPage shouldHaveProducts(int minCount)` — `cards.shouldHave(sizeGreaterThan(minCount - 1))`, вернуть `this`;
- `ProductsPage shouldHaveAllNamesContaining(String substring)`:
  ```java
  names.shouldHave(allMatch(
          "название товара содержит '" + substring + "'",
          name -> name.getText().toLowerCase().contains(substring.toLowerCase())));
  return this;
  ```
  Важно: в `allMatch` в лямбду приходит `WebElement`, а не `SelenideElement` — вызывай `name.getText()`,
  а не `name.$(".productinfo p")` (иначе ошибка компиляции);
- `ProductsPage shouldContainProduct(String name)` — `names.findBy(text(name)).shouldBe(visible)`, вернуть `this`;
- `public ProductCard card(String name)` — `return new ProductCard(cards.findBy(text(name)))`;
- `ProductsPage shouldShowAddedModal(String expectedTitle)` или без параметра —
  `cartModal.$(".modal-title").shouldBe(visible).shouldHave(exactText("Added!"))`, вернуть `this`;
- `CartPage goToCart()` — клик `cartModal.$(".modal-body a[href='/view_cart']")`,
  `return new CartPage().shouldBeOpen();`.

### 6. `CartPage`

Файл: `src/test/java/ru/practice/ui/pages/CartPage.java`.

Поля: `row` → `$("#cart_info_table tbody tr")`, `emptyCart` → `#empty_cart`.

Методы:
- `@Step("Проверить, что открыта корзина") CartPage shouldBeOpen()` —
  `webdriver().shouldHave(urlContaining("/view_cart"))`, вернуть `this`;
- `@Step("Проверить, что в корзине один товар: {title}, цена {price}, количество {quantity}")`  
  `CartPage shouldContainSingleItem(String title, String price, String quantity)` —
  `new CartRow(row).shouldHaveItem(title, price, quantity, price)`, вернуть `this`;
- `@Step("Удалить товар из корзины") CartPage removeItem()` — `new CartRow(row).remove()`, вернуть `this`;
- `@Step("Проверить, что корзина пуста") CartPage shouldBeEmpty()`:
  ```java
  row.shouldNot(exist);
  emptyCart.shouldBe(visible).shouldHave(text("Cart is empty!"));
  return this;
  ```

### 7. Переписать `ProductsAndCartTest`

Файл: `src/test/java/ru/practice/ui/tests/ProductsAndCartTest.java`.

- Класс: `class ProductsAndCartTest extends BaseUiTest`.
- Аннотации класса: `@Epic("UI")`, `@Feature("Товары и корзина")`, `@Owner("yaregtlt")`.
- Удали старый `@BeforeEach` и ненужные теперь импорты Selenide/условий.
- Тест 1 — поиск:
  ```java
  @Test
  @Story("Поиск товаров")
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("Поиск 'Blue' возвращает только товары с Blue в названии")
  void searchProducts() {
      new ProductsPage().open()
              .search("Blue")
              .shouldHaveTitle("SEARCHED PRODUCTS")
              .shouldHaveProducts(1)
              .shouldHaveAllNamesContaining("Blue")
              .shouldContainProduct("Blue Top");
  }
  ```
- Тест 2 — корзина:
  ```java
  @Test
  @Story("Корзина")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("Товар добавляется в корзину и удаляется")
  void addProductToCartAndRemove() {
      ProductsPage products = new ProductsPage().open();
      ProductCard blueTop = products.card("Blue Top");
      String price = blueTop.price();

      blueTop.addToCart();
      CartPage cart = products.shouldShowAddedModal().goToCart();

      cart.shouldContainSingleItem("Blue Top", price, "1")
              .removeItem()
              .shouldBeEmpty();
  }
  ```

`HomeSmokeTest` пока не трогаем — он продолжит работать как есть.

## Требования

- В тесте нет `$`, `$$`, `open`, `cookies`, `Thread.sleep` — только Page Object'ы и аннотации Allure.
- Селекторы и ожидания — в страницах и компонентах; компонент всегда ищет внутри своего `root`.
- `@Step` есть на действиях и проверках страниц/компонентов.
- `ProductsAndCartTest` наследует `BaseUiTest`; `@BeforeEach` с куками не дублируется.
- Все 4 теста зелёные, отчёт Allure собирается.

## Бонус (по желанию)

Проверь, что скриншоты при падении реально попадают в отчёт: временно сломай селектор в
`ProductsPage` (например, `#search_product` → `#search_wrong`), запусти `scripts\mvn.cmd test`,
открой `scripts\mvn.cmd allure:serve` и найди в упавшем тесте вложение со скриншотом.
После проверки верни селектор обратно и убедись, что тесты снова зелёные.

## Как проверить

```bat
scripts\mvn.cmd test
```

Ожидание: `Tests run: 4, Failures: 0, Errors: 0`, `BUILD SUCCESS`.

Затем:

```bat
scripts\mvn.cmd allure:serve
```

В отчёте: Behaviors (`UI → Товары и корзина → Поиск товаров / Корзина`), шаги теста
(«Открыть страницу товаров», «Найти товары по запросу «Blue»», …), вложенные шаги Selenide.

## Что сдать

Напиши «готово», когда тесты зелёные и отчёт открывается. Пришли текст ошибки, если что-то не компилируется
или падает — разберём. После принятия перейдём к модулю 4: **REST Assured и API-тесты**.
