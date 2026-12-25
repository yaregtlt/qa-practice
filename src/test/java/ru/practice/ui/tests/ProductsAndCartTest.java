package ru.practice.ui.tests;

import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practice.ui.components.*;
import ru.practice.ui.pages.CartPage;
import ru.practice.ui.pages.ProductsPage;

@Epic("UI")
@Feature("Товары и корзина")
@Owner("yaregtlt")
class ProductsAndCartTest extends BaseUiTest{
    @Test
    @Story("Поиск товаров")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Поиск 'Blue' возвращает только товары с Blue в названии")
    void searchProducts() {
        new ProductsPage().open()
                .search("Blue")
                .shouldHaveTitle("SEARCHED PRODUCTS")
                .shouldHaveProducts(1)
                .shouldHaveAllNamesContaining("Blue")
                .shouldContainProduct("Blue Top");
    }
    @Test
    @Story("Корзина")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Товар добавляется в корзину и удаляется")
    void addProductToCartAndRemove() {
        ProductsPage products = new ProductsPage().open();
        ProductCard blueTop = products.card("Blue Top");
        String price = blueTop.price();

        blueTop.addToCart();
        CartPage cart = products.shouldShowAddedModal("Added!").goToCart();

        cart.shouldContainSingleItem("Blue Top", price, "1")
                .removeItem()
                .shouldBeEmpty();
    }
}
