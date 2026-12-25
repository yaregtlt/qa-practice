# Как искать селекторы для тестов

## 1. Если сайт открывается в браузере

1. Открой страницу.
2. **F12** → вкладка **Elements** (Элементы).
3. Значок стрелки в левом верхнем углу DevTools (или `Ctrl+Shift+C`) → клик по нужному элементу.
4. В панели справа/снизу — классы, `id`, `href`, `name`, `placeholder`, `data-*`.
5. Проверь селектор в консоли: `$("#search_product")` или `$$(".product-image-wrapper").length`.

## 2. Если сайт в браузере не открывается

В проекте есть сохранённые снимки страниц в папке `reference-pages\`:

| Файл | Что внутри |
|---|---|
| `home.html` | главная страница |
| `products.html` | все товары, форма поиска, модалка `#cartModal`, скрытые `.product-overlay` |
| `products-search-blue.html` | результаты поиска «Blue» |
| `view-cart-empty.html` | пустая корзина (`#empty_cart`) |
| `view-cart-with-item.html` | корзина с Blue Top (строка `#cart_info_table tbody tr`) |
| `login.html` | вход и регистрация |
| `test-cases.html` | список тест-кейсов сайта |
| `api-list.html` | документация API |

С ними можно работать как с обычной страницей:

1. Открой файл в Firefox/Chrome (двойной клик по файлу) или в IntelliJ.
2. **F12** → **Elements** — DevTools работает и на локальном файле.
3. Или в IntelliJ: `Ctrl+F` по видимому тексту («Blue Top», «Add to cart»), затем смотри
   ближайшие `id`, `class`, `href`, `data-product-id`.

Главное помнить: классы вида `dp-1dr6zbu-root` (хешированные) — плохие селекторы,
а `#search_product`, `.shop-menu a[href='/products']`, `.product-overlay .add-to-cart`,
`data-product-id` — хорошие.

## 3. Как обновить снимок страницы

Через `curl` (не требует браузера):

```bat
curl.exe -s -L -o reference-pages\products.html https://automationexercise.com/products
```

Для страниц, которые появляются только после действий (результаты поиска, корзина с товаром),
снимок делается из Selenide-теста:

```java
String html = WebDriverRunner.getWebDriver().getPageSource();
Files.writeString(Path.of("reference-pages/view-cart-with-item.html"), html);
```

## 4. Если тест упал и нужно посмотреть, что было на странице

В `selenide.properties` включены скриншоты и сохранение page source.
Смотри `target\selenide-reports\` — там скриншот и HTML на момент падения.

## 5. Проверить, что селектор уникален

В DevTools → вкладка **Console**:

```js
document.querySelectorAll(".features_items .product-image-wrapper").length
```

Если вернулось больше 1 — селектор не уникален, уточняй (`a[href='/products']`, `#id`, вложенность).
