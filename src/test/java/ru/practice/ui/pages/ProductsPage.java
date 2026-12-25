package ru.practice.ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import static com.codeborne.selenide.CollectionCondition.*;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;
import io.qameta.allure.Step;
import ru.practice.ui.components.Header;
import ru.practice.ui.components.ProductCard;

public class ProductsPage {
    Header header = new Header();
    SelenideElement searchInput = $("#search_product");
    SelenideElement searchButton = $("#submit_search");
    SelenideElement title = $("h2.title");
    ElementsCollection cards = $$(".features_items .product-image-wrapper");
    ElementsCollection names  = $$(".productinfo p");
    SelenideElement cartModal  = $("#cartModal");

    @Step("Открыть страницу товаров")
    public ProductsPage open() {
        Selenide.open("/products");
        header.shouldBeVisible();
        return this;
    }

    @Step("Найти товары по запросу «{query}»")
    public ProductsPage search(String query) {
        searchInput.shouldBe(visible).setValue(query);
        searchButton.click();
        return this;
    }

    @Step("Проверить заголовок страницы")
    public ProductsPage shouldHaveTitle(String expected) {
        title.shouldBe(visible).shouldHave(exactText(expected));
        return this;
    }

    @Step("Проверить, что найдено товаров больше {0}")
    public ProductsPage shouldHaveProducts(int minCount) {
        cards.shouldHave(sizeGreaterThan(minCount - 1));
        return this;
    }

    @Step("Проверить, что все товары содержат {substring}")
    public ProductsPage shouldHaveAllNamesContaining(String substring) {
        names.shouldHave(allMatch(
                "название товара содержит '" + substring + "'",
                name -> name.getText().toLowerCase().contains(substring.toLowerCase())));
        return this;
    }

    @Step("Проверить, что в списке есть товар с названием {name}")
    public ProductsPage shouldContainProduct(String name) {
        names.findBy(text(name)).shouldBe(visible);
        return this;
    }

    public ProductCard card(String name) {
        return new ProductCard(cards.findBy(text(name)));
    }

    @Step("Проверить, что открылось модальное окно")
    public ProductsPage shouldShowAddedModal(String expectedTitle) {
        cartModal.$(".modal-title").shouldBe(visible).shouldHave(exactText(expectedTitle));
        return this;
    }

    @Step("Проверить, что произошел переход в корзину")
    public CartPage goToCart() {
        cartModal.$(".modal-body a[href='/view_cart']").click();
        return new CartPage().shouldBeOpen();
    }
}
