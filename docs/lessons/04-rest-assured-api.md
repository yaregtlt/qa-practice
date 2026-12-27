# Занятие 4. API-тесты: REST Assured, CRUD, модели и JSON Schema

Цель: научиться тестировать HTTP API через REST Assured, освоить сериализацию/десериализацию
через Jackson, проверку JSON Schema и полный CRUD-цикл с уникальными тестовыми данными.

> Что я уже подготовил:
> - зависимости `rest-assured`, `json-schema-validator`, `jackson-databind`, `assertj-core`
>   уже есть в `pom.xml` (были добавлены в скелете проекта);
> - в `src/test/resources/schemas/` лежат две JSON-схемы ответов:
>   `products-list-schema.json` и `brands-list-schema.json`;
> - API-документация стенда: https://automationexercise.com/api_list
>
> API не относится к браузеру — если сайт в Chrome/Firefox не открывается, API-тесты всё равно работают.

## Мини-теория

### Базовый синтаксис REST Assured

```java
Response response = given()          // подготовка запроса: базовый URL, заголовки, параметры
        .baseUri("https://automationexercise.com/api")
        .contentType(ContentType.URLENC)          // application/x-www-form-urlencoded
        .formParam("search_product", "Blue")
        .when()                        // действие
        .post("/searchProduct")
        .then()                        // проверки
        .statusCode(200)
        .extract().response();
```

- `baseUri` — адрес API (у нас `https://automationexercise.com/api`), пути в методах клиента — `/productsList`.
- `formParam` / `formParams(Map)` — тело `application/x-www-form-urlencoded` (как HTML-форма).
- `queryParam` — параметр в URL после `?` (для GET `getUserDetailByEmail?email=...`).
- `.when()` и `.then()` — разделители для читаемости; можно писать `given().when().get(...)`.
- `Response` умеет: `response.jsonPath()`, `response.asString()`, `response.prettyPrint()`, `response.time()`.
- Для отладки: `response.prettyPrint()` печатает тело JSON; `.log().all()` у `given()`/`.then()` — весь запрос/ответ.

### Особенности этого API (проверено на живом стенде)

1. **HTTP-статус почти всегда `200 OK`**, даже когда бизнес-код ошибки. Настоящий код лежит в JSON:
   ```json
   {"responseCode": 400, "message": "Bad request, search_product parameter is missing in POST request."}
   ```
   Поэтому проверяем и HTTP `.statusCode(200)`, и `responseCode` в теле.

2. **Ответ — JSON, но `Content-Type: text/html; charset=utf-8`**. Из-за этого:
   - **нельзя** проверять `.contentType(ContentType.JSON)` — тест упадёт;
   - **не работают** `.then().body("responseCode", equalTo(200))` и `.as(UserResponse.class)`
     (REST Assured по заголовку решает, что это текст, и не парсит JSON);
   - **работают** `response.jsonPath()` и Jackson:
     ```java
     JsonPath json = response.jsonPath();
     int code = json.getInt("responseCode");
     ```
     а также `.body(matchesJsonSchemaInClasspath(...))` — матчер JSON Schema проверяет строку тела целиком.

3. **Поля ответа местами отличаются от параметров запроса**:
   - создаём/обновляем с параметрами `birth_date`, `firstname`, `lastname`, `mobile_number`;
   - получаем в `user`: `birth_day`, `first_name`, `last_name` — и **`mobile_number` в ответе вообще нет**;
   - `birth_month` возвращается как строка-число (`"5"`), поэтому все поля профиля в модели — `String`.

### JSON Schema

JSON Schema описывает структуру ответа: обязательные поля, типы, паттерны. Если API вернёт
неожиданное поле или тип — тест упадёт раньше, чем вы начнёте разбирать бизнес-проверки.

```java
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

response.then()
        .statusCode(200)
        .body(matchesJsonSchemaInClasspath("schemas/products-list-schema.json"));
```

Файл лежит в `src/test/resources/schemas/products-list-schema.json`, поэтому путь в матчере —
относительно `resources`. Схемы написаны на draft-04 — его поддерживает `json-schema-validator`,
подключённый к REST Assured.

### Jackson: модели запроса и ответа

Jackson (`ObjectMapper`) превращает JSON в Java-объекты и наоборот:

```java
ObjectMapper objectMapper = new ObjectMapper();
UserResponse parsed = objectMapper.readValue(response.asString(), UserResponse.class);
UserDetails user = parsed.user();
```

Т.к. `Content-Type` у стенда неправильный, зовём `readValue` от `response.asString()` вручную —
это надёжнее, чем `response.as(...)`.

Модели:
- `AccountData` — данные для запросов create/update. `record` с методом `toFormParams()`,
  который переводит Java-имена в имена параметров API (`birth_date`, `firstname`, ...);
- `UserDetails` — ответ `user` из `getUserDetailByEmail`. В нём `@JsonProperty("birth_day")` и др.
  и `@JsonIgnoreProperties(ignoreUnknown = true)` — чтобы новые поля API не ломали парсинг;
- `UserResponse` — конверт `responseCode` + `message` + `user` (в ошибках `user` отсутствует, в успехе — `message`).

### Клиенты API

Тесты не должны повторять `given().baseUri(...)` в каждом методе. Прячем HTTP в клиенты:
- `CatalogClient` — каталог: товары, бренды, поиск;
- `AccountClient` — аккаунт: create / verifyLogin / detail / update / delete.

Клиент возвращает `Response` (или `ValidatableResponse`), а тест достаёт JSON и делает проверки.
В клиентах только запросы, в тестах — проверки и аннотации Allure; `@Step` на методах клиентов
попадает в отчёт Allure.

### Тестовые данные и изоляция

- Email уникальный на каждый тест: `"qa.practice." + UUID.randomUUID().toString().replace("-", "") + "@example.com"`.
- В `@AfterEach` удаляем аккаунт через `deleteAccount(email, AccountData.DEFAULT_PASSWORD)`,
  чтобы даже упавший тест не оставил мусор. Ответ при уборке не проверяем: если аккаунт уже удалён
  тестом, удаление вернёт `responseCode 404` — это нормально.
- Пароль константой `AccountData.DEFAULT_PASSWORD` — чтобы `@AfterEach` и тесты не разошлись.

## Что нужно сделать

Создай пакеты и классы в `src/test/java/ru/practice/api/`:

```
api/
  config/ApiConfig.java
  clients/CatalogClient.java
  clients/AccountClient.java
  models/AccountData.java
  models/UserDetails.java
  models/UserResponse.java
  tests/CatalogApiTest.java
  tests/AccountApiTest.java
```

### 1. `ru.practice.api.config.ApiConfig`

```java
package ru.practice.api.config;

public final class ApiConfig {
    public static final String BASE_URI = "https://automationexercise.com/api";

    private ApiConfig() {
    }
}
```

### 2. Модели

**`models/AccountData.java`** (можно набрать из примера, это boilerplate-модель):

```java
package ru.practice.api.models;

import java.util.LinkedHashMap;
import java.util.Map;

public record AccountData(
        String name,
        String email,
        String password,
        String title,
        String birthDate,
        String birthMonth,
        String birthYear,
        String firstName,
        String lastName,
        String company,
        String address1,
        String address2,
        String country,
        String zipcode,
        String state,
        String city,
        String mobileNumber
) {
    public static final String DEFAULT_PASSWORD = "Passw0rd123";

    public static AccountData valid(String email) {
        return new AccountData(
                "Yaroslav", email, DEFAULT_PASSWORD, "Mr",
                "15", "5", "1990",
                "Yaroslav", "Tester", "QA",
                "TestStreet1", "Flat2", "India",
                "123456", "Moscow", "Moscow", "71234567890");
    }

    public Map<String, String> toFormParams() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("name", name);
        params.put("email", email);
        params.put("password", password);
        params.put("title", title);
        params.put("birth_date", birthDate);
        params.put("birth_month", birthMonth);
        params.put("birth_year", birthYear);
        params.put("firstname", firstName);
        params.put("lastname", lastName);
        params.put("company", company);
        params.put("address1", address1);
        params.put("address2", address2);
        params.put("country", country);
        params.put("zipcode", zipcode);
        params.put("state", state);
        params.put("city", city);
        params.put("mobile_number", mobileNumber);
        return params;
    }
}
```

**`models/UserDetails.java`**:

```java
package ru.practice.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserDetails(
        Integer id,
        String name,
        String email,
        String title,
        @JsonProperty("birth_day") String birthDay,
        @JsonProperty("birth_month") String birthMonth,
        @JsonProperty("birth_year") String birthYear,
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        String company,
        String address1,
        String address2,
        String country,
        String state,
        String city,
        String zipcode
) {
}
```

**`models/UserResponse.java`**:

```java
package ru.practice.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserResponse(int responseCode, String message, UserDetails user) {
}
```

### 3. `clients/CatalogClient.java`

Все методы возвращают `Response`, каждый помечен `@Step("...")` с описанием запроса.
База — `ApiConfig.BASE_URI`. Для POST с формой — `.contentType(ContentType.URLENC)`.

```java
package ru.practice.api.clients;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.practice.api.config.ApiConfig;

import static io.restassured.RestAssured.given;

public class CatalogClient {

    @Step("GET /productsList")
    public Response getProducts() {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .when()
                .get("/productsList");
    }

    @Step("POST /searchProduct, search_product={query}")
    public Response searchProduct(String query) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .formParam("search_product", query)
                .when()
                .post("/searchProduct");
    }

    // Остальные методы сделай по аналогии:
    // @Step("POST /productsList") Response postProducts()          -> post("/productsList")
    // @Step("GET /brandsList")   Response getBrands()              -> get("/brandsList")
    // @Step("PUT /brandsList")   Response putBrands()              -> put("/brandsList")
    // @Step("POST /searchProduct без параметра search_product")
    //     Response searchProductWithoutQuery()                     -> post("/searchProduct") без formParam
}
```

### 4. `clients/AccountClient.java`

```java
public class AccountClient {

    @Step("POST /createAccount")
    public Response createAccount(AccountData account) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .formParams(account.toFormParams())
                .when()
                .post("/createAccount");
    }

    @Step("GET /getUserDetailByEmail")
    public Response getUserDetailByEmail(String email) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .queryParam("email", email)
                .when()
                .get("/getUserDetailByEmail");
    }

    // Ещё методы:
    // @Step("POST /verifyLogin")
    //     Response verifyLogin(String email, String password)      -> POST /verifyLogin, formParam email и password
    // @Step("POST /verifyLogin без пароля")
    //     Response verifyLoginWithoutPassword(String email)        -> POST /verifyLogin, только formParam email
    // @Step("DELETE /verifyLogin")
    //     Response deleteVerifyLogin()                             -> delete("/verifyLogin")
    // @Step("PUT /updateAccount")
    //     Response updateAccount(AccountData account)              -> PUT /updateAccount, formParams(account.toFormParams())
    // @Step("DELETE /deleteAccount")
    //     Response deleteAccount(String email, String password)    -> DELETE /deleteAccount, formParam email и password
}
```

Для PUT и DELETE с формой тоже ставь `.contentType(ContentType.URLENC)` — проверено, стенд принимает
`email`/`password` в теле запроса.

### 5. `tests/CatalogApiTest.java` — 7 тестов

Аннотации класса: `@Epic("API")`, `@Feature("Каталог товаров")`, `@Owner("yaregtlt")`.
Поле: `private final CatalogClient catalogClient = new CatalogClient();`.

Проверки:
- HTTP-статус — `response.then().statusCode(200);`
- тело — `response.jsonPath()` + AssertJ (`assertThat(...)`)
- схема — `response.then().body(matchesJsonSchemaInClasspath("schemas/...json"));`
- время ответа — `assertThat(response.time()).isLessThan(10_000L);` (мс; проверь в тесте `getProducts`).

Тесты:

1. `getProductsReturnsProductsList` (`@Story("Список товаров")`, `@Severity(BLOCKER)`)
   - `GET /productsList`: HTTP 200, время < 10_000 мс, схема `schemas/products-list-schema.json`;
   - `json.getInt("responseCode")` = 200, `json.getInt("products[0].id")` > 0;
   - `json.getList("products.name", String.class)` — не пустой, содержит `"Blue Top"`;
   - `json.getList("products.price", String.class)` — каждый элемент матчится `^Rs\. \d+$`.

2. `getBrandsReturnsBrandsList` (`@Story("Бренды")`, `@Severity(NORMAL)`)
   - `GET /brandsList`: HTTP 200, схема `schemas/brands-list-schema.json`;
   - `responseCode` = 200; список `brands.brand` не пустой и содержит `"Polo"`, `"Madame"`, `"Babyhug"`.

3. `searchProductReturnsMatchingProducts` (`@Story("Поиск товаров")`, `@Severity(CRITICAL)`)
   - `searchProduct("Blue")`: HTTP 200, схема `schemas/products-list-schema.json`;
   - `responseCode` = 200; список `products.name` не пустой, содержит `"Blue Top"`;
   - **каждое** название содержит `"blue"` без учёта регистра:
     ```java
     assertThat(names).allMatch(name -> name.toLowerCase().contains("blue"));
     ```

4. `searchProductWithNoMatchesReturnsEmptyList` (`@Story("Поиск товаров")`, `@Severity(NORMAL)`)
   - `searchProduct("zzzz-no-such-product")`: HTTP 200, `responseCode` = 200;
   - `json.getList("products.name", String.class)` — пустой список.

5. `searchProductWithoutQueryReturnsBadRequest` (`@Story("Поиск товаров")`, `@Severity(NORMAL)`)
   - `searchProductWithoutQuery()`: HTTP 200, `responseCode` = 400,
     `message` = `"Bad request, search_product parameter is missing in POST request."`.

6. `postProductsIsNotAllowed` (`@Story("Список товаров")`, `@Severity(NORMAL)`)
   - `postProducts()`: HTTP 200, `responseCode` = 405,
     `message` = `"This request method is not supported."`.

7. `putBrandsIsNotAllowed` (`@Story("Бренды")`, `@Severity(MINOR)`)
   - `putBrands()`: HTTP 200, `responseCode` = 405, то же сообщение.

У всех тестовых методов — `@Test`, `@Story`, `@Severity`, `@DisplayName` на русском.

### 6. `tests/AccountApiTest.java` — 5 тестов

Аннотации класса: `@Epic("API")`, `@Feature("Аккаунт")`, `@Owner("yaregtlt")`.

Поля и фикстуры:
```java
private final AccountClient accountClient = new AccountClient();
private final ObjectMapper objectMapper = new ObjectMapper();
private String email;

@BeforeEach
void generateUniqueEmail() {
    email = "qa.practice." + UUID.randomUUID().toString().replace("-", "") + "@example.com";
}

@AfterEach
void deleteTestAccount() {
    accountClient.deleteAccount(email, AccountData.DEFAULT_PASSWORD);
}
```

Два приватных хелпера:
```java
private void assertMessage(Response response, int expectedCode, String expectedMessage) {
    response.then().statusCode(200);
    JsonPath json = response.jsonPath();
    assertThat(json.getInt("responseCode")).isEqualTo(expectedCode);
    assertThat(json.getString("message")).isEqualTo(expectedMessage);
}

private UserResponse parseUserResponse(Response response) {
    try {
        return objectMapper.readValue(response.asString(), UserResponse.class);
    } catch (JsonProcessingException e) {
        throw new AssertionError("Не удалось разобрать JSON: " + response.asString(), e);
    }
}
```

Тесты:

1. `accountCrudLifecycle` (`@Story("Аккаунт: CRUD")`, `@Severity(BLOCKER)`,
   `@DisplayName("Создание, вход, чтение, обновление и удаление аккаунта")`)

   ```java
   AccountData account = AccountData.valid(email);

   // 1. Регистрация
   assertMessage(accountClient.createAccount(account), 201, "User created!");

   // 2. Вход
   assertMessage(accountClient.verifyLogin(email, account.password()), 200, "User exists!");

   // 3. Чтение: JsonPath-проверки
   Response detailsResponse = accountClient.getUserDetailByEmail(email);
   detailsResponse.then().statusCode(200);
   JsonPath detailsJson = detailsResponse.jsonPath();
   assertThat(detailsJson.getInt("responseCode")).isEqualTo(200);
   assertThat(detailsJson.getString("user.email")).isEqualTo(email);
   assertThat(detailsJson.getString("user.name")).isEqualTo(account.name());
   assertThat(detailsJson.getString("user.first_name")).isEqualTo(account.firstName());
   assertThat(detailsJson.getString("user.last_name")).isEqualTo(account.lastName());
   assertThat(detailsJson.getString("user.birth_day")).isEqualTo(account.birthDate());
   assertThat(detailsJson.getString("user.birth_month")).isEqualTo(account.birthMonth());
   assertThat(detailsJson.getString("user.birth_year")).isEqualTo(account.birthYear());
   assertThat(detailsJson.getString("user.city")).isEqualTo(account.city());
   assertThat(detailsJson.getString("user.country")).isEqualTo(account.country());

   // 4. Чтение через Jackson-модель
   UserResponse createdResponse = parseUserResponse(detailsResponse);
   UserDetails created = createdResponse.user();
   assertThat(createdResponse.responseCode()).isEqualTo(200);
   assertThat(created.id()).isNotNull();
   assertThat(created.email()).isEqualTo(email);

   // 5. Обновление
   AccountData updated = new AccountData(
           "Yaroslav Updated", email, account.password(), "Mr",
           "20", "12", "1991",
           "Yaroslav", "Updated", "QA Lab",
           "New Street 2", "Office 3", "India",
           "654321", "SPb", "SPb", "79990001122");
   assertMessage(accountClient.updateAccount(updated), 200, "User updated!");

   // 6. Проверяем изменения через модель
   Response updatedResponse = accountClient.getUserDetailByEmail(email);
   updatedResponse.then().statusCode(200);
   UserDetails actual = parseUserResponse(updatedResponse).user();
   assertThat(actual.id()).isEqualTo(created.id());
   assertThat(actual.name()).isEqualTo("Yaroslav Updated");
   assertThat(actual.lastName()).isEqualTo("Updated");
   assertThat(actual.company()).isEqualTo("QA Lab");
   assertThat(actual.address1()).isEqualTo("New Street 2");
   assertThat(actual.city()).isEqualTo("SPb");
   assertThat(actual.birthDay()).isEqualTo("20");

   // 7. Удаление
   assertMessage(accountClient.deleteAccount(email, account.password()), 200, "Account deleted!");

   // 8. После удаления аккаунта больше нет
   Response afterDelete = accountClient.getUserDetailByEmail(email);
   afterDelete.then().statusCode(200);
   JsonPath deletedJson = afterDelete.jsonPath();
   assertThat(deletedJson.getInt("responseCode")).isEqualTo(404);
   assertThat(deletedJson.getString("message"))
           .isEqualTo("Account not found with this email, try another email!");
   ```

   Обрати внимание: `id` аккаунта сохраняется после обновления (проверяем `actual.id()` = `created.id()`),
   а `mobile_number` в ответе `getUserDetailByEmail` не приходит — его не проверяем.

2. `createDuplicateAccountIsRejected` (`@Story("Регистрация")`, `@Severity(NORMAL)`)
   - `AccountData account = AccountData.valid(email);`
   - первое создание: `assertMessage(accountClient.createAccount(account), 201, "User created!");`
   - повторное с тем же email: `assertMessage(accountClient.createAccount(account), 400, "Email already exists!");`

3. `verifyLoginWithWrongPasswordReturnsNotFound` (`@Story("Вход")`, `@Severity(NORMAL)`)
   - создаём аккаунт (`201`, `"User created!"`);
   - `accountClient.verifyLogin(email, "wrong-password")` → `assertMessage(..., 404, "User not found!")`.

4. `verifyLoginWithoutPasswordReturnsBadRequest` (`@Story("Вход")`, `@Severity(NORMAL)`)
   - `accountClient.verifyLoginWithoutPassword(email)` → HTTP 200, `responseCode` 400,
     `message` = `"Bad request, email or password parameter is missing in POST request."`.

5. `deleteVerifyLoginIsNotAllowed` (`@Story("Вход")`, `@Severity(MINOR)`)
   - `accountClient.deleteVerifyLogin()` → HTTP 200, `responseCode` 405,
     `message` = `"This request method is not supported."`.

### Шпаргалка по ответам API

| Запрос | HTTP | `responseCode` | `message` / тело |
|---|---|---|---|
| `GET /productsList` | 200 | 200 | `products[]` |
| `POST /productsList` | 200 | 405 | `This request method is not supported.` |
| `GET /brandsList` | 200 | 200 | `brands[]` |
| `PUT /brandsList` | 200 | 405 | `This request method is not supported.` |
| `POST /searchProduct` с `search_product` | 200 | 200 | `products[]` (может быть пустым) |
| `POST /searchProduct` без параметра | 200 | 400 | `Bad request, search_product parameter is missing in POST request.` |
| `POST /verifyLogin` (верные данные) | 200 | 200 | `User exists!` |
| `POST /verifyLogin` (неверный пароль) | 200 | 404 | `User not found!` |
| `POST /verifyLogin` без пароля | 200 | 400 | `Bad request, email or password parameter is missing in POST request.` |
| `DELETE /verifyLogin` | 200 | 405 | `This request method is not supported.` |
| `POST /createAccount` | 200 | 201 | `User created!` |
| `POST /createAccount` (email занят) | 200 | 400 | `Email already exists!` |
| `GET /getUserDetailByEmail?email=` | 200 | 200 | `user{...}` |
| `GET /getUserDetailByEmail` (нет аккаунта) | 200 | 404 | `Account not found with this email, try another email!` |
| `PUT /updateAccount` | 200 | 200 | `User updated!` |
| `DELETE /deleteAccount` | 200 | 200 | `Account deleted!` |
| `DELETE /deleteAccount` (неверный пароль) | 200 | 404 | `Account not found!` |

## Требования

- REST Assured (`given()...`) — только в клиентах; в тестах — `Response`, `JsonPath`, Jackson, AssertJ.
- В тестах нет `$`/`$$`/Selenide — API-тесты не запускают браузер.
- Не проверяем `Content-Type: application/json` и не используем `.then().body("путь", матчер)` / `.as(Class)`
  — из-за `text/html` в ответе они не работают; используем `response.jsonPath()`, Jackson и
  `matchesJsonSchemaInClasspath(...)`.
- Каждый тест с аккаунтом использует уникальный email и убирает за собой в `@AfterEach`.
- Все методы клиентов помечены `@Step` с понятным описанием; у тестов — `@Epic`/`@Feature`/`@Owner`/`@Story`/`@Severity`/`@DisplayName`.
- Никаких `Thread.sleep`.

## Как проверить

```bat
scripts\mvn.cmd test
```

Ожидание: `Tests run: 16, Failures: 0, Errors: 0` (4 UI-теста из модулей 1–3 + 12 API-тестов).
UI-тесты могут быть недоступны, если сайт временно отдаёт 520 — API-тесты при этом должны проходить;
можно запускать только их:

```bat
scripts\mvn.cmd test -Dtest=CatalogApiTest,AccountApiTest
```

Отчёт Allure: `scripts\mvn.cmd allure:serve` — в нём должно быть два Epic: `UI` и `API`,
у API-тестов — шаги `GET /productsList`, `POST /searchProduct, search_product=Blue` и т.д.

## Что сдать

Напиши «готово», когда API-тесты зелёные (пришли количество пройденных и текст ошибки, если что-то упало).
После принятия перейдём к модулю 5 — **гибридным тестам (API + UI)**.
