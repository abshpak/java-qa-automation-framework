package io.github.abshpak.ui.products;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.HomePage;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.core.testing.Features.PRODUCTS;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Feature(PRODUCTS)
class ProductPageTests extends BaseUiTest {

    private static final int FIRST_CARD = 0;

    @Test
    @DisplayName("Страница товара показывает те же название и цену, что и карточка в каталоге")
    void shouldShowSameNameAndPriceWhenProductOpenedFromCatalog() {
        // Arrange
        var card = new HomePage().openPage().productCard(FIRST_CARD);
        var expectedName = card.name();
        var expectedPrice = card.price();

        // Act
        var productPage = card.open();

        // Assert
        assertSoftly(softly -> {
            softly.assertThat(productPage.name()).isEqualTo(expectedName);
            softly.assertThat(productPage.unitPrice()).isEqualByComparingTo(expectedPrice);
        });
    }
}
