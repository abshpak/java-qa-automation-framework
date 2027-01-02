package io.github.abshpak.ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.github.abshpak.ui.pages.components.ProductCard;
import io.qameta.allure.Step;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.cssClass;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static io.github.abshpak.ui.support.UiConditions.NON_BLANK_TEXT;

/**
 * Toolshop home page: the product catalog.
 */
public class HomePage extends BasePage {

    private static final String PATH = "/";
    private static final String PRODUCT_NAME = "[data-test='product-name']";
    private static final String PRODUCT_CARD = "a[data-test^='product-']";
    private static final String IN_STOCK_PRODUCT_CARD = PRODUCT_CARD + ":not(:has([data-test='out-of-stock']))";
    private static final String SEARCH_QUERY = "[data-test='search-query']";
    private static final String SEARCH_SUBMIT = "[data-test='search-submit']";
    // rendered only after the search results replace the catalog
    private static final String SEARCH_COMPLETED = "[data-test='search_completed']";
    // Toolshop uses data-test="filters" for both the button and the panel
    // Toolshop uses data-test="filters" for both the button and the panel, only the button toggles something
    private static final String FILTERS_TOGGLE = "[data-test='filters'][data-bs-toggle='collapse']";
    private static final String FILTERS = "#filters";
    // Bootstrap adds this class when the opening animation is over
    private static final String OPENED = "show";

    private final ElementsCollection productNames = $$(PRODUCT_NAME).as("Названия товаров в каталоге");
    private final ElementsCollection productCards = $$(PRODUCT_CARD).as("Карточки товаров в каталоге");
    private final SelenideElement firstInStockCard =
            $(IN_STOCK_PRODUCT_CARD).as("Первая карточка товара в наличии");
    private final SelenideElement searchQuery = $(SEARCH_QUERY).as("Поле поиска");
    private final SelenideElement searchSubmit = $(SEARCH_SUBMIT).as("Кнопка \"Search\"");
    private final SelenideElement searchCompleted = $(SEARCH_COMPLETED).as("Результаты поиска");
    private final SelenideElement filtersToggle = $(FILTERS_TOGGLE).as("Кнопка \"Filters\"");
    private final SelenideElement filters = $(FILTERS).as("Панель поиска и фильтров");

    @Step("[ui] Открыть главную страницу")
    public HomePage openPage() {
        open(PATH);
        return this;
    }

    /**
     * On narrow screens search, sorting and filters are hidden behind a button.
     */
    @Step("[ui] Открыть панель поиска и фильтров")
    public HomePage openFilters() {
        filtersToggle.click();
        filters.shouldHave(cssClass(OPENED));
        return this;
    }

    /**
     * Names of the products shown in the grid, read once the cards are filled with data.
     */
    @Step("[ui] Получить названия товаров в каталоге")
    public List<String> getProductNames() {
        productNames.shouldHave(sizeGreaterThan(0));
        productNames.first().shouldHave(NON_BLANK_TEXT);
        return productNames.texts();
    }

    public ProductCard firstProductCard() {
        return new ProductCard(productCards.first().as("Первая карточка товара в каталоге"));
    }

    /**
     * The first product that can be bought. Orders lower the stock on a shared stand,
     * so the first card of the catalog may be sold out.
     */
    public ProductCard firstInStockProductCard() {
        return new ProductCard(firstInStockCard);
    }

    @Step("[ui] Найти товары по запросу \"{term}\"")
    public HomePage search(String term) {
        searchQuery.setValue(term);
        searchSubmit.click();
        searchCompleted.shouldBe(visible);
        return this;
    }
}
