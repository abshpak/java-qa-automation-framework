package io.github.abshpak.ui.header;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.HomePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
