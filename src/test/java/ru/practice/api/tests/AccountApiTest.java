package ru.practice.api.tests;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.*;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practice.api.clients.AccountClient;
import ru.practice.api.clients.CatalogClient;
import ru.practice.api.models.AccountData;
import ru.practice.api.models.UserDetails;
import ru.practice.api.models.UserResponse;
import java.util.List;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

@Epic("API")
@Feature("Аккаунт")
@Owner("yaregtlt")
public class AccountApiTest {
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

    @Test
    @Story("Аккаунт: CRUD")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Создание, вход, чтение, обновление и удаление аккаунта")
    void accountCrudLifecycle() {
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
    }

    @Test
    @Story("Регистрация")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Создание дубля существующего аккаунта")
    void createDuplicateAccountIsRejected() {
        AccountData account = AccountData.valid(email);
        assertMessage(accountClient.createAccount(account), 201, "User created!");
        assertMessage(accountClient.createAccount(account), 400, "Email already exists!");
    }

    @Test
    @Story("Вход")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Вход с неправильным паролем")
    void verifyLoginWithWrongPasswordReturnsNotFound() {
        AccountData account = AccountData.valid(email);
        assertMessage(accountClient.createAccount(account), 201, "User created!");
        assertMessage(accountClient.verifyLogin(email, "wrong-password"), 404, "User not found!");
    }

    @Test
    @Story("Вход")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Вход без ввода пароля")
    void verifyLoginWithoutPasswordReturnsBadRequest() {
        AccountData account = AccountData.valid(email);
        assertMessage(accountClient.createAccount(account), 201, "User created!");
        Response detailsResponse = accountClient.verifyLoginWithoutPassword(email);
        detailsResponse.then().statusCode(200);
        JsonPath detailsJson = detailsResponse.jsonPath();
        assertThat(detailsJson.getInt("responseCode")).isEqualTo(400);
        assertThat(detailsJson.getString("message ")).
                isEqualTo("Bad request, email or password parameter is missing in POST request.");
    }

    @Test
    @Story("Вход")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("Удаление аккаунта без ввода пароля")
    void deleteVerifyLoginIsNotAllowed() {
        AccountData account = AccountData.valid(email);
        assertMessage(accountClient.createAccount(account), 201, "User created!");
        Response detailsResponse = accountClient.deleteVerifyLogin();
        detailsResponse.then().statusCode(200);
        JsonPath detailsJson = detailsResponse.jsonPath();
        assertThat(detailsJson.getInt("responseCode")).isEqualTo(405);
        assertThat(detailsJson.getString("message ")).
                isEqualTo("This request method is not supported.");
    }
}
