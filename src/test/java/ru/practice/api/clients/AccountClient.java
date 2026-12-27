package ru.practice.api.clients;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.practice.api.config.ApiConfig;
import ru.practice.api.models.AccountData;
import static io.restassured.RestAssured.*;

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

    @Step("POST /verifyLogin")
    public Response verifyLogin(String email, String password) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .formParams("email",email)
                .formParams("password",password)
                .when()
                .post("/verifyLogin");
    }

    @Step("POST /verifyLogin без пароля")
    public Response verifyLoginWithoutPassword(String email) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .formParams("email",email)
                .when()
                .post("/verifyLogin");
    }

    @Step("DELETE /verifyLogin")
    public Response deleteVerifyLogin() {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .when()
                .delete("/verifyLogin");
    }

    @Step("PUT /updateAccount")
    public Response updateAccount(AccountData account) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .formParams(account.toFormParams())
                .when()
                .put("/updateAccount");
    }

    @Step("DELETE /deleteAccount")
    public Response deleteAccount(String email, String password) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .formParams("email",email)
                .formParams("password",password)
                .when()
                .delete("/deleteAccount");
    }
}