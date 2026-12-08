package io.github.abshpak.ui.pages;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

/**
 * Sign-in page.
 */
public class LoginPage {

    private static final String LOGIN_FORM = "[data-test='login-form']";

    public LoginPage shouldBeOpened() {
        $(LOGIN_FORM).shouldBe(visible);
        return this;
    }
}
