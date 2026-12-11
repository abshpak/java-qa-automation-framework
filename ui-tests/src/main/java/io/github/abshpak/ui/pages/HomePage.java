package io.github.abshpak.ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.github.abshpak.ui.pages.components.ProductCard;
import io.qameta.allure.Step;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static io.github.abshpak.ui.pages.UiConditions.NON_BLANK_TEXT;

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
    private static final String PRODUCT_CARD_ALIAS = "Карточка товара №%d в каталоге";

    private final ElementsCollection productNames = $$(PRODUCT_NAME).as("Названия товаров в каталоге");
    private final ElementsCollection productCards = $$(PRODUCT_CARD).as("Карточки товаров в каталоге");
    private final SelenideElement searchQuery = $(SEARCH_QUERY).as("Поле поиска");
    private final SelenideElement searchSubmit = $(SEARCH_SUBMIT).as("Кнопка «Search»");
    private final SelenideElement searchCompleted = $(SEARCH_COMPLETED).as("Результаты поиска");

    @Step("[ui] Открыть главную страницу")
    public HomePage openPage() {
        open(PATH);
        return this;
    }

    /**
     * Names of the products shown in the grid, read once the cards are filled with data.
     */
    public List<String> productNames() {
        productNames.shouldHave(sizeGreaterThan(0));
        productNames.first().shouldHave(NON_BLANK_TEXT);
        return productNames.texts();
    }

    public ProductCard productCard(int index) {
        var card = productCards.get(index).as(PRODUCT_CARD_ALIAS.formatted(index + 1));
        return new ProductCard(card);
    }

    @Step("[ui] Найти товары по запросу \"{term}\"")
    public HomePage search(String term) {
        searchQuery.setValue(term);
        searchSubmit.click();
        searchCompleted.shouldBe(visible);
        return this;
    }
}
