package io.github.abshpak.ui.search;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.HomePage;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.core.testing.Features.PRODUCTS;
import static io.github.abshpak.ui.data.CatalogTestData.SEARCH_TERM;
import static org.assertj.core.api.Assertions.assertThat;

@Feature(PRODUCTS)
class SearchTests extends BaseUiTest {

    @Test
    @DisplayName("Поиск по названию показывает только подходящие товары")
    void shouldShowOnlyMatchingProductsWhenSearchedByName() {
        // Arrange
        var homePage = new HomePage().openPage();

        // Act
        homePage.search(SEARCH_TERM);

        // Assert
        assertThat(homePage.getProductNames())
                .isNotEmpty()
                .allSatisfy(name -> assertThat(name).containsIgnoringCase(SEARCH_TERM));
    }
}
