package io.github.abshpak.ui.home;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.HomePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.matchText;
import static io.github.abshpak.core.testing.Tags.SMOKE;

@Tag(SMOKE)
class HomePageTests extends BaseUiTest {

    private static final String NON_BLANK_TEXT = "\\S";

    @Test
    @DisplayName("Главная страница показывает каталог товаров с названиями")
    void shouldShowProductNamesWhenHomePageOpened() {
        // Act
        var homePage = new HomePage().openPage();

        // Assert
        homePage.productNames()
                .shouldHave(sizeGreaterThan(0))
                .first()
                .shouldHave(matchText(NON_BLANK_TEXT));
    }
}
