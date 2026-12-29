package io.github.abshpak.ui.session;

import io.github.abshpak.api.dto.LoginRequestDto;
import io.github.abshpak.api.services.ToolshopService;
import io.qameta.allure.Step;

import java.util.Optional;

import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.sessionStorage;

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
    private static final String CART_ID_KEY = "cart_id";
    // localStorage().setItem() would print the token in the Allure report, a plain script does not
    private static final String SAVE_TO_LOCAL_STORAGE_SCRIPT = "localStorage.setItem(arguments[0], arguments[1])";

    private BrowserSession() {
    }

    @Step("[ui] Войти через API как {credentials.email} и передать токен в браузер")
    public static void loginAs(LoginRequestDto credentials) {
        var token = new ToolshopService().users().login(credentials).getAccessToken();
        open(START_PAGE);
        executeJavaScript(SAVE_TO_LOCAL_STORAGE_SCRIPT, AUTH_TOKEN_KEY, token);
    }

    /**
     * Deletes the server-side cart created in this browser, if any.
     * Toolshop keeps the cart id in sessionStorage under {@code cart_id}.
     */
    @Step("[ui] Удалить корзину браузера через API")
    public static void deleteCart() {
        Optional.ofNullable(sessionStorage().getItem(CART_ID_KEY))
                .ifPresent(cartId -> new ToolshopService().carts().deleteCart(cartId));
    }
}
