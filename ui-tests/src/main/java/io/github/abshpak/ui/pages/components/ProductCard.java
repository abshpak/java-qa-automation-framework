package io.github.abshpak.ui.pages.components;

import com.codeborne.selenide.SelenideElement;
import io.github.abshpak.ui.pages.Prices;
import io.github.abshpak.ui.pages.ProductPage;
import io.qameta.allure.Step;

import java.math.BigDecimal;

import static io.github.abshpak.ui.pages.UiConditions.NON_BLANK_TEXT;

/**
 * A product card in the catalog grid.
 */
public class ProductCard {

    private static final String NAME = "[data-test='product-name']";
    private static final String PRICE = "[data-test='product-price']";

    private final SelenideElement root;

    public ProductCard(SelenideElement root) {
        this.root = root;
    }

    public String name() {
        return root.$(NAME).shouldHave(NON_BLANK_TEXT).getText();
    }

    public BigDecimal price() {
        return Prices.parse(root.$(PRICE).shouldHave(NON_BLANK_TEXT).getText());
    }

    @Step("[ui] Открыть страницу товара из каталога")
    public ProductPage open() {
        root.click();
        return new ProductPage();
    }
}
