package io.github.abshpak.ui.pages.components;

import com.codeborne.selenide.SelenideElement;
import io.github.abshpak.ui.pages.ProductPage;
import io.github.abshpak.ui.support.Prices;
import io.qameta.allure.Step;

import java.math.BigDecimal;

import static io.github.abshpak.ui.support.UiConditions.NON_BLANK_TEXT;

/**
 * A product card in the catalog grid.
 */
public class ProductCard {

    private static final String NAME = "[data-test='product-name']";
    private static final String PRICE = "[data-test='product-price']";

    private final SelenideElement root;
    private final SelenideElement name;
    private final SelenideElement price;

    public ProductCard(SelenideElement root) {
        this.root = root;
        this.name = root.$(NAME).as("Название в карточке товара");
        this.price = root.$(PRICE).as("Цена в карточке товара");
    }

    @Step("[ui] Получить название из карточки товара")
    public String getName() {
        return name.shouldHave(NON_BLANK_TEXT).getText();
    }

    @Step("[ui] Получить цену из карточки товара")
    public BigDecimal getPrice() {
        return Prices.parse(price.shouldHave(NON_BLANK_TEXT).getText());
    }

    @Step("[ui] Открыть страницу товара из каталога")
    public ProductPage open() {
        root.click();
        return new ProductPage();
    }
}
