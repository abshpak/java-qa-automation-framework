package io.github.abshpak.api.users;

import io.github.abshpak.api.BaseApiTest;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.api.data.ErrorsTestData.UNAUTHORIZED;
import static io.github.abshpak.api.data.UsersTestData.BEARER_TOKEN_TYPE;
import static io.github.abshpak.api.data.UsersTestData.registeredCustomer;
import static io.github.abshpak.api.data.UsersTestData.unknownUser;
import static io.github.abshpak.core.testing.Features.AUTH;
import static io.github.abshpak.core.testing.Tags.SMOKE;
import static org.assertj.core.api.Assertions.assertThat;

@Feature(AUTH)
class UsersAuthTests extends BaseApiTest {

    @Test
    @DisplayName("Покупатель входит и получает Bearer-токен")
    @Tag(SMOKE)
    void shouldReturnBearerTokenWhenCustomerLogsIn() {
        // Arrange
        var credentials = registeredCustomer();

        // Act
        var actualToken = toolshop.users().login(credentials);

        // Assert
        assertThat(actualToken.getAccessToken()).isNotBlank();
        assertThat(actualToken.getTokenType()).isEqualToIgnoringCase(BEARER_TOKEN_TYPE);
        assertThat(actualToken.getExpiresIn()).isPositive();
    }

    @Test
    @DisplayName("С токеном возвращается профиль вошедшего покупателя")
    @Tag(SMOKE)
    void shouldReturnCurrentUserWhenRequestHasValidToken() {
        // Arrange
        var credentials = registeredCustomer();
        var token = toolshop.users().login(credentials).getAccessToken();

        // Act
        var actualUser = toolshop.withToken(token).users().getCurrentUser();

        // Assert
        assertThat(actualUser.getEmail()).isEqualTo(credentials.getEmail());
        assertThat(actualUser.getId()).isNotBlank();
    }

    @Test
    @DisplayName("Вход несуществующего пользователя отклоняется с 401")
    void shouldReturnUnauthorizedWhenUserDoesNotExist() {
        // Act
        var actualError = toolshop.users().loginUnauthorized(unknownUser());

        // Assert
        assertThat(actualError.getError()).isEqualTo(UNAUTHORIZED);
    }

    @Test
    @DisplayName("Профиль без токена недоступен")
    void shouldRejectCurrentUserRequestWhenTokenMissing() {
        // Act
        var actualError = toolshop.users().getCurrentUserUnauthorized();

        // Assert
        assertThat(actualError.getMessage()).isEqualTo(UNAUTHORIZED);
    }
}
