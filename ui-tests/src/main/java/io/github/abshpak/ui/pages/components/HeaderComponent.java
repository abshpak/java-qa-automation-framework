package io.github.abshpak.ui.pages.components;

import com.codeborne.selenide.SelenideElement;
import io.github.abshpak.ui.pages.LoginPage;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static io.github.abshpak.ui.support.UiConditions.NON_BLANK_TEXT;

/**
 * Site header shown on every page.
 */
public class HeaderComponent {

    private static final String SIGN_IN = "[data-test='nav-sign-in']";
    private static final String USER_MENU = "[data-test='nav-menu']";
    private static final String CART_QUANTITY = "[data-test='cart-quantity']";

    private final SelenideElement signInLink = $(SIGN_IN).as("Ссылка \"Sign in\" в шапке");
    private final SelenideElement userMenu = $(USER_MENU).as("Меню пользователя в шапке");
    private final SelenideElement cartQuantity = $(CART_QUANTITY).as("Счетчик товаров в корзине (шапка)");

    @Step("[ui] Нажать \"Sign in\" в шапке")
    public LoginPage signIn() {
        signInLink.click();
        return new LoginPage();
    }

    @Step("[ui] Получить имя пользователя из шапки")
    public String getUserName() {
        return userMenu.shouldHave(NON_BLANK_TEXT).getText();
    }

    // The counter changes over time, so wait for the expected value
    // instead of reading whatever is shown right now.
    @Step("[ui] Проверить, что в корзине {expected} шт.")
    public HeaderComponent shouldHaveCartQuantity(int expected) {
        cartQuantity.shouldHave(exactText(String.valueOf(expected)));
        return this;
    }
}
