package io.github.abshpak.ui.pages;

import com.codeborne.selenide.ElementsCollection;
import io.github.abshpak.ui.pages.components.HeaderComponent;
import io.github.abshpak.ui.pages.components.ProductCard;

import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Toolshop home page: the product catalog.
 */
public class HomePage {

    private static final String PATH = "/";
    private static final String PRODUCT_NAME = "[data-test='product-name']";
    private static final String PRODUCT_CARD = "a[data-test^='product-']";

    public HomePage openPage() {
        open(PATH);
        return this;
    }

    public ElementsCollection productNames() {
        return $$(PRODUCT_NAME);
    }

    public ProductCard productCard(int index) {
        return new ProductCard($$(PRODUCT_CARD).get(index));
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }
}
