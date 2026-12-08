package io.github.abshpak.ui.auth;

import io.github.abshpak.api.dto.LoginRequestDto;
import io.github.abshpak.api.services.ToolshopService;
import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.AccountPage;
import io.github.abshpak.ui.pages.LoginPage;
import io.github.abshpak.ui.session.BrowserSession;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.api.data.UsersTestData.registeredCustomer;
import static io.github.abshpak.api.data.UsersTestData.unknownUser;
import static io.github.abshpak.core.testing.Features.AUTH;
import static org.assertj.core.api.Assertions.assertThat;

@Feature(AUTH)
class LoginTests extends BaseUiTest {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Invalid email or password";

    private final ToolshopService toolshop = new ToolshopService();

    @Test
    @DisplayName("Покупатель входит через форму и видит свое имя в шапке")
    void shouldShowCustomerNameWhenLoggedInThroughForm() {
        // Arrange
        var credentials = registeredCustomer();
        var expectedName = fullNameOf(credentials);

        // Act
        var accountPage = new LoginPage().openPage().loginAs(credentials);

        // Assert
        accountPage.shouldBeOpened();
        assertThat(accountPage.header().userName()).isEqualTo(expectedName);
    }

    @Test
    @DisplayName("Неизвестный пользователь видит сообщение о неверных данных")
    void shouldShowErrorWhenCredentialsAreInvalid() {
        // Arrange
        var loginPage = new LoginPage().openPage();

        // Act
        loginPage.loginWithInvalidCredentials(unknownUser());

        // Assert
        assertThat(loginPage.errorMessage()).isEqualTo(INVALID_CREDENTIALS_MESSAGE);
    }

    @Test
    @DisplayName("После входа через API кабинет открывается без формы входа")
    void shouldOpenAccountWhenSessionPreparedThroughApi() {
        // Arrange
        var credentials = registeredCustomer();
        var expectedName = fullNameOf(credentials);
        BrowserSession.loginAs(credentials);

        // Act
        var accountPage = new AccountPage().openPage();

        // Assert
        accountPage.shouldBeOpened();
        assertThat(accountPage.header().userName()).isEqualTo(expectedName);
    }

    private String fullNameOf(LoginRequestDto credentials) {
        var token = toolshop.users().login(credentials).getAccessToken();
        var profile = toolshop.withToken(token).users().getCurrentUser();
        return profile.getFirstName() + " " + profile.getLastName();
    }
}
