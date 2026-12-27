package ru.practice.api.tests;


import io.qameta.allure.*;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practice.api.clients.CatalogClient;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

@Epic("API")
@Feature("Каталог товаров")
@Owner("yaregtlt")
public class CatalogApiTest {
    private final CatalogClient catalogClient = new CatalogClient();

    @Test
    @Story("Список товаров")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("GET /productsList ответил HTTP 200 и вернул результат")
    void getProductsReturnsProductsList() {
        Response getProduct = new CatalogClient().getProducts();
        JsonPath json = getProduct.jsonPath();
        getProduct.then().statusCode(200);
        assertThat(getProduct.time()).isLessThan(10_000L);
        getProduct.then().body(matchesJsonSchemaInClasspath(
                "schemas/products-list-schema.json"));
        assertThat(json.getInt("responseCode")).isEqualTo(200);
        assertThat(json.getList("products.name", String.class)).isNotEmpty().contains("Blue Top");
        assertThat(json.getList("products.price", String.class)).allMatch(price -> price.matches("^Rs\\. \\d+$"));
    }

    @Test
    @Story("Бренды")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("GET /brandsList ответил HTTP 200 и вернул результат")
    void getBrandsReturnsBrandsList() {
        Response getBrands = new CatalogClient().getBrands();
        JsonPath json = getBrands.jsonPath();
        getBrands.then().statusCode(200);
        getBrands.then().body(matchesJsonSchemaInClasspath(
                "schemas/brands-list-schema.json"));
        assertThat(json.getInt("responseCode")).isEqualTo(200);
        assertThat(json.getList("brands.brand", String.class)).isNotEmpty().contains("Polo","Madame","Babyhug");
    }

    @Test
    @Story("Поиск товаров")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("POST /searchProduct ответил HTTP 200 и вернул результат")
    void searchProductReturnsMatchingProducts() {
        Response searchProduct = new CatalogClient().searchProduct("Blue");
        JsonPath json = searchProduct.jsonPath();
        List<String> names = json.getList("products.name", String.class);
        searchProduct.then().statusCode(200);
        assertThat(json.getInt("responseCode")).isEqualTo(200);
        searchProduct.then().body(matchesJsonSchemaInClasspath(
                "schemas/products-list-schema.json"));
        assertThat(names).isNotEmpty().contains("Blue Top");
        assertThat(names).allMatch(name -> name.toLowerCase().contains("blue"));
    }

    @Test
    @Story("Поиск товаров")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("POST /searchProduct несуществующего товара ответил HTTP 200 и вернул пустой результат")
    void searchProductWithNoMatchesReturnsEmptyList() {
        Response searchProduct = new CatalogClient().searchProduct("zzzz-no-such-product");
        JsonPath json = searchProduct.jsonPath();
        searchProduct.then().statusCode(200);
        assertThat(json.getInt("responseCode")).isEqualTo(200);
        assertThat(json.getList("products.name", String.class)).isEmpty();
    }

    @Test
    @Story("Поиск товаров")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("POST /searchProduct без входных параметров возвращает ошибку")
    void searchProductWithoutQueryReturnsBadRequest() {
        Response searchProduct = new CatalogClient().searchProductWithoutQuery();
        JsonPath json = searchProduct.jsonPath();
        searchProduct.then().statusCode(200);
        assertThat(json.getInt("responseCode")).isEqualTo(400);
        assertThat(json.getString("message")).isEqualTo("Bad request, search_product parameter is missing in POST request.");
    }

    @Test
    @Story("Список товаров")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("POST /postProducts возвращает ошибку")
    void postProductsIsNotAllowed() {
        Response postProducts = new CatalogClient().postProducts();
        JsonPath json = postProducts.jsonPath();
        postProducts.then().statusCode(200);
        assertThat(json.getInt("responseCode")).isEqualTo(405);
        assertThat(json.getString("message")).isEqualTo("This request method is not supported.");
    }

    @Test
    @Story("Бренды")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("PUT /brandsList возвращает ошибку")
    void putBrandsIsNotAllowed() {
        Response postProducts = new CatalogClient().putBrands();
        JsonPath json = postProducts.jsonPath();
        postProducts.then().statusCode(200);
        assertThat(json.getInt("responseCode")).isEqualTo(405);
        assertThat(json.getString("message")).isEqualTo("This request method is not supported.");
    }
}
