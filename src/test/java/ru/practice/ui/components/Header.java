package ru.practice.ui.components;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;

public class Header {
    private final SelenideElement logo = $(".logo img");
    private final SelenideElement productsLink = $(".shop-menu a[href='/products']");

    @Step("Проверить, что шапка сайта отображается")
    public Header shouldBeVisible() {
        logo.shouldBe(visible);
        productsLink.shouldBe(visible);
        return this;
    }
}
