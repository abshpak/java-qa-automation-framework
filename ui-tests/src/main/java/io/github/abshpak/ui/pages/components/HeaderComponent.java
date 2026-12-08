package io.github.abshpak.ui.pages.components;

import io.github.abshpak.ui.pages.LoginPage;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static io.github.abshpak.ui.pages.UiConditions.NON_BLANK_TEXT;

/**
 * Site header shown on every page.
 */
public class HeaderComponent {

    private static final String SIGN_IN = "[data-test='nav-sign-in']";
    private static final String USER_MENU = "[data-test='nav-menu']";
    private static final String CART_QUANTITY = "[data-test='cart-quantity']";

    @Step("[ui] Нажать \"Sign in\" в шапке")
    public LoginPage signIn() {
        $(SIGN_IN).click();
        return new LoginPage();
    }

    public String userName() {
        return $(USER_MENU).shouldHave(NON_BLANK_TEXT).getText();
    }

    // The counter changes over time, so wait for the expected value
    // instead of reading whatever is shown right now.
    @Step("[ui] Проверить, что в корзине {expected} шт.")
    public HeaderComponent shouldHaveCartQuantity(int expected) {
        $(CART_QUANTITY).shouldHave(exactText(String.valueOf(expected)));
        return this;
    }
}
