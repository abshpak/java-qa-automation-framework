package io.github.abshpak.ui.session;

import io.github.abshpak.api.dto.LoginRequestDto;
import io.github.abshpak.api.services.ToolshopService;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.localStorage;
import static com.codeborne.selenide.Selenide.open;

/**
 * Prepares browser state through the API instead of the UI.
 * <p>
 * Toolshop keeps the JWT in localStorage under {@code auth-token}. Logging in through
 * the API and storing the token there gives the same state as the login form,
 * so tests that are not about logging in skip it.
 */
public final class BrowserSession {

    private static final String AUTH_TOKEN_KEY = "auth-token";
    private static final String START_PAGE = "/";

    private BrowserSession() {
    }

    @Step("[ui] Войти через API как {credentials.email} и передать токен в браузер")
    public static void loginAs(LoginRequestDto credentials) {
        var token = new ToolshopService().users().login(credentials).getAccessToken();
        open(START_PAGE);
        localStorage().setItem(AUTH_TOKEN_KEY, token);
    }
}
