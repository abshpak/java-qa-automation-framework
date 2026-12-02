package io.github.abshpak.api.users;

import io.github.abshpak.api.BaseApiTest;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.api.data.UsersTestData.registeredCustomer;
import static io.github.abshpak.api.data.UsersTestData.unknownUser;
import static io.github.abshpak.core.testing.Features.AUTH;
import static io.github.abshpak.core.testing.Tags.SMOKE;
import static org.assertj.core.api.Assertions.assertThat;

@Feature(AUTH)
class UsersAuthTests extends BaseApiTest {

    private static final String BEARER_TOKEN_TYPE = "bearer";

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
        // Arrange
        var credentials = unknownUser();
        var expectedError = "Unauthorized";

        // Act
        var actualError = toolshop.users().loginUnauthorized(credentials);

        // Assert
        assertThat(actualError.getError()).isEqualTo(expectedError);
    }

    @Test
    @DisplayName("Профиль без токена недоступен")
    void shouldRejectCurrentUserRequestWhenTokenMissing() {
        // Act + Assert: клиент проверяет код 401
        toolshop.users().getCurrentUserUnauthorized();
    }
}
