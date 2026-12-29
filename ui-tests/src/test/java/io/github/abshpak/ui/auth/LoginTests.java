package io.github.abshpak.ui.auth;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.AccountPage;
import io.github.abshpak.ui.pages.LoginPage;
import io.github.abshpak.ui.session.BrowserSession;
import io.github.abshpak.ui.steps.CustomerSteps;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.api.data.UsersTestData.registeredCustomer;
import static io.github.abshpak.api.data.UsersTestData.unknownUser;
import static io.github.abshpak.core.testing.Features.AUTH;
import static io.github.abshpak.ui.data.LoginTestData.INVALID_CREDENTIALS_MESSAGE;
import static org.assertj.core.api.Assertions.assertThat;

@Feature(AUTH)
class LoginTests extends BaseUiTest {

    private final CustomerSteps customerSteps = new CustomerSteps();

    @Test
    @DisplayName("Покупатель входит через форму и видит свое имя в шапке")
    void shouldShowCustomerNameWhenLoggedInThroughForm() {
        // Arrange
        var credentials = registeredCustomer();
        var expectedName = customerSteps.getFullName(credentials);

        // Act
        var accountPage = new LoginPage().openPage().loginAs(credentials);

        // Assert
        accountPage.shouldBeOpened();
        assertThat(accountPage.header().getUserName()).isEqualTo(expectedName);
    }

    @Test
    @DisplayName("Неизвестный пользователь видит сообщение о неверных данных")
    void shouldShowErrorWhenCredentialsAreInvalid() {
        // Arrange
        var loginPage = new LoginPage().openPage();

        // Act
        loginPage.loginWithInvalidCredentials(unknownUser());

        // Assert
        assertThat(loginPage.getErrorMessage()).isEqualTo(INVALID_CREDENTIALS_MESSAGE);
    }

    @Test
    @DisplayName("После входа через API кабинет открывается без формы входа")
    void shouldOpenAccountWhenSessionPreparedThroughApi() {
        // Arrange
        var credentials = registeredCustomer();
        var expectedName = customerSteps.getFullName(credentials);
        BrowserSession.loginAs(credentials);

        // Act
        var accountPage = new AccountPage().openPage();

        // Assert
        accountPage.shouldBeOpened();
        assertThat(accountPage.header().getUserName()).isEqualTo(expectedName);
    }
}
