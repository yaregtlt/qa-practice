# Занятие 2. Selenide: коллекции, действия, модальные окна и корзина

> Если сайт не открывается в обычном браузере — разметка для всех шагов есть в снимках
> `reference-pages\products.html`, `products-search-blue.html`, `view-cart-with-item.html`.
> Как с ними работать: `docs\selector-hunting.md`. Тесты запускаются как обычно (headless Firefox).

## Мини-теория

### Коллекции `$$`

```java
ElementsCollection items = $$(".product-image-wrapper");

items.shouldHave(sizeGreaterThan(0));   // ждёт, что элементов больше 0
items.shouldHave(empty);                // коллекция пуста
items.shouldHave(allMatch("описание", element -> element.getText().contains("...")));
items.findBy(text("Blue Top"));         // подходящий элемент из коллекции (с ожиданием)
```

Условия коллекций (`CollectionCondition.*`) ждут выполнения, как и `shouldBe` у элемента.

### Действия

```java
$("#search_product").setValue("Blue");   // очистить поле и ввести текст
$("#submit_search").click();
blueTop.hover();                         // наведение курсора
```

Вложенный поиск: `card.$(".product-overlay")` ищет элемент **внутри** карточки, а не по всей странице.

### `getText()` и CSS

`getText()` возвращает текст так, как его видит пользователь. Учитывается `text-transform: uppercase` из CSS:
на странице результатов поиска `h2.title` вернёт `SEARCHED PRODUCTS`, хотя в HTML написано «Searched Products».
Поэтому в проверке — `exactText("SEARCHED PRODUCTS")`.

### Ожидания для браузера и исчезновения

```java
webdriver().shouldHave(urlContaining("/view_cart"));   // ждёт URL
row.shouldNot(exist);                                  // строки больше нет в DOM
$("#empty_cart").shouldBe(visible);                    // блок пустой корзины видим
```

- `exist` — элемент есть в DOM, `visible` — ещё и видим;
- `hidden` — не видим или отсутствует в DOM;
- `disappear` — ждёт, что элемент пропадёт.

### Изоляция тестов

Корзина хранится в cookie сессии. Если куки не чистить, товары копятся от теста к тесту,
и тесты начинают зависеть от порядка запуска. Поэтому в `@BeforeEach`:

```java
@BeforeEach
void setUp() {
    open("https://automationexercise.com/");   // 1. браузер должен быть уже запущен
    cookies().clear();                         // 2. Selenide.cookies() -> CookieStore
    open("https://automationexercise.com/products"); // 3. открываем стенд с чистыми куками
}
```

> В старых уроках встречается `clearBrowserCookies()`. С Selenide 7.17 он устарел
> (`@Deprecated`), актуальная замена — `cookies().clear()`.
> Важно: `cookies().clear()` **не запускает браузер сам** — если вызвать его до первого `open()`,
> получишь `IllegalStateException: No webdriver is bound to current thread`.
> У `CookieStore` есть и другие методы: `add(...)`, `delete(name)`, `get(name)`, `getAll()`, `size()`.

## Задание

Создай `src/test/java/ru/practice/ui/tests/ProductsAndCartTest.java`
(package-private класс, два теста, `@BeforeEach` из примера выше).

### Тест 1. `searchProducts`

1. Введи `Blue` в поле поиска `#search_product`.
2. Нажми кнопку `#submit_search`.
3. Проверь заголовок `h2.title`: видим и `exactText("SEARCHED PRODUCTS")` (именно капсом).
4. Проверь, что карточек результатов `.features_items .product-image-wrapper` больше нуля (`sizeGreaterThan(0)`).
5. Проверь, что название каждого товара `.productinfo p` содержит `blue` без учёта регистра — через `allMatch(...)`:
   ```java
   $$(".productinfo p").shouldHave(allMatch(
           "название товара содержит 'Blue'",
           element -> element.getText().toLowerCase().contains("blue")));
   ```
6. Проверь, что среди названий есть `Blue Top`:
   ```java
   $$(".productinfo p").findBy(text("Blue Top")).shouldBe(visible);
   ```

### Тест 2. `addProductToCartAndRemove`

1. Найди карточку товара `Blue Top`:
   ```java
   SelenideElement blueTop = $$(".product-image-wrapper").findBy(text("Blue Top"));
   ```
2. Запомни цену из карточки (не хардкодь `Rs. 500`):
   ```java
   String price = blueTop.$(".productinfo h2").getText();
   ```
3. Наведи курсор на карточку (`hover()`) и убедись, что оверлей `.product-overlay` видим.
4. Нажми кнопку добавления в оверлее: `blueTop.$(".product-overlay .add-to-cart").click()`.
5. Проверь модальное окно: `#cartModal .modal-title` видим и `exactText("Added!")`.
6. Нажми в модалке `View Cart`: `$("#cartModal .modal-body a[href='/view_cart']").click()`.
7. Дождись перехода: `webdriver().shouldHave(urlContaining("/view_cart"))`.
8. Проверь строку корзины (`#cart_info_table tbody tr`):
   - название `.cart_description h4 a` — `exactText("Blue Top")`;
   - цена `.cart_price p` — `exactText(price)`;
   - количество `.cart_quantity button` — `exactText("1")`;
   - сумма `.cart_total .cart_total_price` — `exactText(price)`.
9. Удали товар: `row.$(".cart_delete a").click();`
   Проверь, что строка исчезла (`row.shouldNot(exist)`) и появился блок пустой корзины
   `#empty_cart` с текстом `Cart is empty!`.

## Требования

- Только Selenide-условия и `webdriver().shouldHave(...)` — никаких `Thread.sleep`.
- `@BeforeEach` чистит куки — тесты независимы и проходят в любом порядке.
- Цена не захардкожена, а взята из карточки и сравнена с ценой/суммой в корзине.
- Осмысленные имена, без неиспользуемых импортов; `public` у класса и методов можно не писать.

## Если тест не нашёл элемент

1. Открой `target\selenide-reports\` → последний `.html` и `.png`.
2. Посмотри `<title>` страницы:
   - `automationexercise.com | 520: Web server is returning an unknown error`
     (или другой код 5xx) — это сбой на стороне сайта. Подожди минуту и перезапусти тест,
     селекторы тут не виноваты.
   - нормальный заголовок сайта — тогда ищи ошибку в селекторе/ожидании.

## Как проверить

```bat
scripts\mvn.cmd test
```

Ожидание: `Tests run: 2, Failures: 0, Errors: 0` для `ProductsAndCartTest`
(и `Tests run: 4` при запуске всего проекта).

## Что сдать

Напиши «готово» после зелёного прогона. Если что-то не находится или падает — присылай текст ошибки, разберём.
