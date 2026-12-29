package io.github.abshpak.ui.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Customer account overview, available only when signed in.
 */
public class AccountPage extends BasePage {

    private static final String PATH = "/account";
    private static final String PAGE_TITLE = "[data-test='page-title']";
    private static final String TITLE_TEXT = "My account";

    private final SelenideElement pageTitle = $(PAGE_TITLE).as("Заголовок личного кабинета");

    @Step("[ui] Открыть личный кабинет")
    public AccountPage openPage() {
        open(PATH);
        return this;
    }

    @Step("[ui] Проверить, что открыт личный кабинет")
    public AccountPage shouldBeOpened() {
        pageTitle.shouldHave(exactText(TITLE_TEXT));
        return this;
    }
}
