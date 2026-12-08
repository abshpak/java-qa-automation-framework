package io.github.abshpak.ui.pages;

import io.github.abshpak.api.dto.LoginRequestDto;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.SetValueOptions.withText;
import static io.github.abshpak.ui.pages.UiConditions.NON_BLANK_TEXT;

/**
 * Sign-in page.
 */
public class LoginPage extends BasePage {

    private static final String PATH = "/auth/login";
    private static final String LOGIN_FORM = "[data-test='login-form']";
    private static final String EMAIL = "[data-test='email']";
    private static final String PASSWORD = "[data-test='password']";
    private static final String SUBMIT = "[data-test='login-submit']";
    private static final String LOGIN_ERROR = "[data-test='login-error']";

    @Step("[ui] Открыть страницу входа")
    public LoginPage openPage() {
        open(PATH);
        return this;
    }

    public LoginPage shouldBeOpened() {
        $(LOGIN_FORM).shouldBe(visible);
        return this;
    }

    @Step("[ui] Войти через форму как {credentials.email}")
    public AccountPage loginAs(LoginRequestDto credentials) {
        submit(credentials);
        return new AccountPage();
    }

    @Step("[ui] Попытаться войти через форму как {credentials.email}")
    public LoginPage loginWithInvalidCredentials(LoginRequestDto credentials) {
        submit(credentials);
        return this;
    }

    public String errorMessage() {
        return $(LOGIN_ERROR).shouldHave(NON_BLANK_TEXT).getText();
    }

    private void submit(LoginRequestDto credentials) {
        $(EMAIL).setValue(credentials.getEmail());
        $(PASSWORD).setValue(withText(credentials.getPassword()).sensitive());
        $(SUBMIT).click();
    }
}
