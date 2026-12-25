package ru.practice.ui.tests;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;
import static org.assertj.core.api.Assertions.assertThat;

class HomeSmokeTest {

    @Test
    public void homePageLoads() {
        SelenideElement pageLogo = $(".logo img");
        SelenideElement iconHome = $(".shop-menu a[href='/']");
        SelenideElement iconProduct = $(".shop-menu a[href='/products']");
        SelenideElement iconCart = $(".shop-menu a[href='/view_cart']");
        SelenideElement iconLogin = $(".shop-menu a[href='/login']");

        open("https://automationexercise.com/");
        assertThat(title()).isEqualTo("Automation Exercise");
        pageLogo.shouldBe(visible);
        iconHome.shouldBe(visible).shouldHave(text("Home"));
        iconProduct.shouldBe(visible).shouldHave(text("Products"));
        iconCart.shouldBe(visible).shouldHave(text("Cart"));
        iconLogin.shouldBe(visible).shouldHave(text("Signup / Login"));
    }

    @Test
    public void openProductsPage() {
        SelenideElement iconProduct = $(".shop-menu a[href='/products']");
        ElementsCollection items = $$(".features_items .product-image-wrapper");
        open("https://automationexercise.com/");
        iconProduct.click();
        webdriver().shouldHave(urlContaining("/products"));
        $("h2.title").shouldBe(visible).shouldHave(exactText("All Products"));
        items.shouldHave(sizeGreaterThan(0));
    }
}
