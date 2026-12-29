package io.github.abshpak.ui.pages;

import com.codeborne.selenide.SelenideElement;
import io.github.abshpak.ui.support.Prices;
import io.qameta.allure.Step;

import java.math.BigDecimal;

import static com.codeborne.selenide.Selenide.$;
import static io.github.abshpak.ui.support.UiConditions.NON_BLANK_TEXT;

/**
 * Product details page.
 */
public class ProductPage extends BasePage {

    // h1: the catalog cards use the same data-test on h5, which may still be
    // in the DOM right after navigation
    private static final String PRODUCT_NAME = "h1[data-test='product-name']";
    private static final String UNIT_PRICE = "[data-test='unit-price']";
    private static final String ADD_TO_CART = "[data-test='add-to-cart']";

    private final SelenideElement productName = $(PRODUCT_NAME).as("Название на странице товара");
    private final SelenideElement unitPrice = $(UNIT_PRICE).as("Цена на странице товара");
    private final SelenideElement addToCartButton = $(ADD_TO_CART).as("Кнопка \"Add to cart\"");

    @Step("[ui] Получить название на странице товара")
    public String getName() {
        return productName.shouldHave(NON_BLANK_TEXT).getText();
    }

    @Step("[ui] Получить цену на странице товара")
    public BigDecimal getUnitPrice() {
        return Prices.parse(unitPrice.shouldHave(NON_BLANK_TEXT).getText());
    }

    @Step("[ui] Добавить товар в корзину")
    public ProductPage addToCart() {
        addToCartButton.click();
        return this;
    }
}
