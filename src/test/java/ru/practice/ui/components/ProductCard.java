package ru.practice.ui.components;

import com.codeborne.selenide.SelenideElement;
import static com.codeborne.selenide.Condition.visible;
import io.qameta.allure.Step;

public class ProductCard {
    private final SelenideElement root;

    public ProductCard(SelenideElement root) {
        this.root = root;
    }

    @Step("Прочитать цену товара")
    public String price() {
        return root.$(".productinfo h2").getText();
    }

    @Step("Добавить товар в корзину")
    public void addToCart() {
        root.scrollTo();
        root.hover();
        root.$(".product-overlay").shouldBe(visible);
        root.$(".product-overlay .add-to-cart").click();
    }
}
