package io.github.abshpak.ui.header;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.HomePage;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.core.testing.Features.AUTH;

@Feature(AUTH)
class HeaderTests extends BaseUiTest {

    @Test
    @DisplayName("Кнопка входа в шапке открывает страницу входа")
    void shouldOpenLoginPageWhenSignInClicked() {
        // Arrange
        var homePage = new HomePage().openPage();

        // Act
        var loginPage = homePage.header().signIn();

        // Assert
        loginPage.shouldBeOpened();
    }
}
