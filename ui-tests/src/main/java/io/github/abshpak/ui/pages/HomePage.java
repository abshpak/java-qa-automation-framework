package io.github.abshpak.ui.pages;

import com.codeborne.selenide.ElementsCollection;

import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Toolshop home page: the product catalog.
 */
public class HomePage {

    private static final String PATH = "/";
    private static final String PRODUCT_NAME = "[data-test='product-name']";

    public HomePage openPage() {
        open(PATH);
        return this;
    }

    public ElementsCollection productNames() {
        return $$(PRODUCT_NAME);
    }
}
