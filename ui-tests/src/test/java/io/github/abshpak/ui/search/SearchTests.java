package io.github.abshpak.ui.search;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.HomePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SearchTests extends BaseUiTest {

    private static final String SEARCH_TERM = "pliers";

    @Test
    @DisplayName("Поиск по названию показывает только подходящие товары")
    void shouldShowOnlyMatchingProductsWhenSearchedByName() {
        // Arrange
        var homePage = new HomePage().openPage();

        // Act
        homePage.search(SEARCH_TERM);

        // Assert
        assertThat(homePage.productNames().texts())
                .isNotEmpty()
                .allSatisfy(name -> assertThat(name).containsIgnoringCase(SEARCH_TERM));
    }
}
