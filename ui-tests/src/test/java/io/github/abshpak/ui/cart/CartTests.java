package io.github.abshpak.ui.cart;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.HomePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CartTests extends BaseUiTest {

    private static final int FIRST_CARD = 0;
    private static final int ONE_ITEM = 1;

    @Test
    @DisplayName("Добавленный товар отображается в счетчике корзины")
    void shouldShowOneItemInCartWhenProductAdded() {
        // Arrange
        var productPage = new HomePage().openPage().productCard(FIRST_CARD).open();

        // Act
        productPage.addToCart();

        // Assert
        productPage.header().shouldHaveCartQuantity(ONE_ITEM);
    }
}
