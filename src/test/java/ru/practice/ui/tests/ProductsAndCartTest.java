package ru.practice.ui.tests;

import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.CollectionCondition.allMatch;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.WebDriverConditions.*;

class ProductsAndCartTest {
    @BeforeEach
    void setUp() {
        open("https://automationexercise.com/");
        cookies().clear();
        open("https://automationexercise.com/products");
    }
    @Test
    public void searchProducts() {
        $("#search_product").setValue("Blue");
        $("#submit_search").click();
        $("h2.title").shouldBe(visible).shouldHave(exactText("SEARCHED PRODUCTS"));
        $$(".features_items .product-image-wrapper").shouldHave(sizeGreaterThan(0));
        $$(".productinfo p").shouldHave(allMatch("название товара содержит 'Blue'",
                element -> element.getText().toLowerCase().contains("blue")));
        $$(".productinfo p").findBy(text("Blue Top")).shouldBe(visible);
    }
    @Test
    public void  addProductToCartAndRemove() {
        SelenideElement blueTop = $$(".product-image-wrapper").findBy(text("Blue Top"));
        String price = blueTop.$(".productinfo h2").getText();
        blueTop.hover();
        blueTop.$(".product-overlay").shouldBe(visible);
        blueTop.$(".product-overlay .add-to-cart").click();
        $("#cartModal .modal-title").shouldBe(visible).shouldHave(exactText("Added!"));
        $("#cartModal .modal-body a[href='/view_cart']").click();
        webdriver().shouldHave(urlContaining("/view_cart"));
        SelenideElement row = $("#cart_info_table tbody tr");
        row.shouldBe(visible);
        row.$(".cart_description h4 a").shouldHave(exactText("Blue Top"));
        row.$(".cart_price p").shouldHave(exactText(price));
        row.$(".cart_quantity button").shouldHave(exactText("1"));
        row.$(".cart_total .cart_total_price").shouldHave(exactText(price));
        row.$(".cart_delete a").click();
        row.shouldNot(exist);
        $("#empty_cart").shouldBe(visible).shouldHave(text("Cart is empty!"));
    }
}
