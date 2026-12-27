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

    @Step("POST /productsList")
    public Response postProducts() {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .when()
                .post("/productsList");
    }

    @Step("GET /brandsList")
    public Response getBrands() {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .when()
                .get("/brandsList");
    }

    @Step("PUT /brandsList")
    public Response putBrands() {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .when()
                .put("/brandsList");
    }

    @Step("POST /searchProduct без параметра search_product")
    public Response searchProductWithoutQuery() {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType(ContentType.URLENC)
                .when()
                .post("/searchProduct");
    }
}