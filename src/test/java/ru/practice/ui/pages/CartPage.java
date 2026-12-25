package ru.practice.ui.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.practice.ui.components.CartRow;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

public class CartPage {
    SelenideElement row = $("#cart_info_table tbody tr");
    SelenideElement emptyCart  = $("#empty_cart");

    @Step("Проверить, что открыта корзина")
    public CartPage shouldBeOpen() {
        webdriver().shouldHave(urlContaining("/view_cart"));
        return this;
    }

    @Step("Проверить, что в корзине один товар: {title}, цена {price}, количество {quantity}")
    public CartPage shouldContainSingleItem(String title, String price, String quantity) {
        new CartRow(row).shouldHaveItem(title, price, quantity, price);
        return this;
    }

    @Step("Удалить товар из корзины")
    public CartPage removeItem() {
        new CartRow(row).remove();
        return this;
    }

    @Step("Проверить, что корзина пуста")
    public CartPage shouldBeEmpty() {
        row.shouldNot(exist);
        emptyCart.shouldBe(visible).shouldHave(text("Cart is empty!"));
        return this;
    }
}
