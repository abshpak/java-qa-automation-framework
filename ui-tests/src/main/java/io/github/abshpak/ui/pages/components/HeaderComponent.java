package io.github.abshpak.ui.pages.components;

import io.github.abshpak.ui.pages.LoginPage;

import static com.codeborne.selenide.Selenide.$;

/**
 * Site header shown on every page.
 */
public class HeaderComponent {

    private static final String SIGN_IN = "[data-test='nav-sign-in']";

    public LoginPage signIn() {
        $(SIGN_IN).click();
        return new LoginPage();
    }
}
