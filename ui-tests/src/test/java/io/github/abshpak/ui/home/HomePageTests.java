package io.github.abshpak.ui.home;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.HomePage;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.core.testing.Features.PRODUCTS;
import static io.github.abshpak.core.testing.Tags.SMOKE;
import static org.assertj.core.api.Assertions.assertThat;

@Tag(SMOKE)
@Feature(PRODUCTS)
class HomePageTests extends BaseUiTest {

    @Test
    @DisplayName("Главная страница показывает каталог товаров с названиями")
    void shouldShowProductNamesWhenHomePageOpened() {
        // Act
        var productNames = new HomePage().openPage().getProductNames();

        // Assert
        assertThat(productNames)
                .isNotEmpty()
                .allSatisfy(name -> assertThat(name).isNotBlank());
    }
}
