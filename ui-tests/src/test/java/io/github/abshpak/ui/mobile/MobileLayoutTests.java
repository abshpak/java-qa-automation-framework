package io.github.abshpak.ui.mobile;

import io.github.abshpak.ui.BaseMobileUiTest;
import io.github.abshpak.ui.pages.HomePage;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.core.testing.Features.AUTH;
import static io.github.abshpak.core.testing.Features.PRODUCTS;
import static io.github.abshpak.ui.data.CatalogTestData.SEARCH_TERM;
import static org.assertj.core.api.Assertions.assertThat;

class MobileLayoutTests extends BaseMobileUiTest {

    @Test
    @Feature(AUTH)
    @DisplayName("На телефоне страница входа открывается через мобильное меню")
    void shouldOpenLoginPageWhenSignInClickedInMobileMenu() {
        // Arrange
        var homePage = new HomePage().openPage();

        // Act
        var loginPage = homePage.header().openMenu().signIn();

        // Assert
        loginPage.shouldBeOpened();
    }

    @Test
    @Feature(PRODUCTS)
    @DisplayName("На телефоне поиск через панель фильтров показывает только подходящие товары")
    void shouldShowOnlyMatchingProductsWhenSearchedFromMobileFilters() {
        // Arrange
        var homePage = new HomePage().openPage();

        // Act
        homePage.openFilters().search(SEARCH_TERM);

        // Assert
        assertThat(homePage.getProductNames())
                .isNotEmpty()
                .allSatisfy(name -> assertThat(name).containsIgnoringCase(SEARCH_TERM));
    }
}
