package io.github.abshpak.ui.pages;

import com.codeborne.selenide.ElementsCollection;
import io.github.abshpak.ui.pages.components.ProductCard;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Toolshop home page: the product catalog.
 */
public class HomePage extends BasePage {

    private static final String PATH = "/";
    private static final String PRODUCT_NAME = "[data-test='product-name']";
    private static final String PRODUCT_CARD = "a[data-test^='product-']";
    private static final String SEARCH_QUERY = "[data-test='search-query']";
    private static final String SEARCH_SUBMIT = "[data-test='search-submit']";
    // rendered only after the search results replace the catalog
    private static final String SEARCH_COMPLETED = "[data-test='search_completed']";

    @Step("[ui] Открыть главную страницу")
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

    @Step("[ui] Найти товары по запросу \"{term}\"")
    public HomePage search(String term) {
        $(SEARCH_QUERY).setValue(term);
        $(SEARCH_SUBMIT).click();
        $(SEARCH_COMPLETED).shouldBe(visible);
        return this;
    }
}
