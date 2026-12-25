package ru.practice.ui.components;

import com.codeborne.selenide.SelenideElement;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;
import io.qameta.allure.Step;

public class CartRow {
    private final SelenideElement root;

    public CartRow(SelenideElement root) {
        this.root = root;
    }
    @Step("Проверить товар в корзине: {title}, цена {price}, количество {quantity}, сумма {total}")
    public CartRow shouldHaveItem(String title, String price, String quantity, String total) {
        root.shouldBe(visible);
        root.$(".cart_description h4 a").shouldHave(exactText(title));
        root.$(".cart_price p").shouldHave(exactText(price));
        root.$(".cart_quantity button").shouldHave(exactText(quantity));
        root.$(".cart_total .cart_total_price").shouldHave(exactText(total));
        return this;
    }
    @Step("Удалить товар из корзины")
    public void remove() {
        root.$(".cart_delete a").click();
    }
}
