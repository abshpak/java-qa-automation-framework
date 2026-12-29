package io.github.abshpak.ui.pages;

import com.codeborne.selenide.SelenideElement;
import io.github.abshpak.api.dto.LoginRequestDto;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.SetValueOptions.withText;
import static io.github.abshpak.ui.support.UiConditions.NON_BLANK_TEXT;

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

    private final SelenideElement loginForm = $(LOGIN_FORM).as("Форма входа");
    private final SelenideElement emailField = $(EMAIL).as("Поле \"Email address\"");
    private final SelenideElement passwordField = $(PASSWORD).as("Поле \"Password\"");
    private final SelenideElement submitButton = $(SUBMIT).as("Кнопка \"Login\"");
    private final SelenideElement loginError = $(LOGIN_ERROR).as("Сообщение об ошибке входа");

    @Step("[ui] Открыть страницу входа")
    public LoginPage openPage() {
        open(PATH);
        return this;
    }

    @Step("[ui] Проверить, что открыта страница входа")
    public LoginPage shouldBeOpened() {
        loginForm.shouldBe(visible);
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

    @Step("[ui] Получить сообщение об ошибке входа")
    public String getErrorMessage() {
        return loginError.shouldHave(NON_BLANK_TEXT).getText();
    }

    private void submit(LoginRequestDto credentials) {
        emailField.setValue(credentials.getEmail());
        passwordField.setValue(withText(credentials.getPassword()).sensitive());
        submitButton.click();
    }
}
