package io.github.abshpak.ui.cart;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.HomePage;
import io.github.abshpak.ui.session.BrowserSession;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.core.testing.Features.CART;

@Feature(CART)
class CartTests extends BaseUiTest {

    private static final int FIRST_CARD = 0;
    private static final int ONE_ITEM = 1;

    // Runs before BaseUiTest closes the browser, so the cart id is still readable
    @AfterEach
    void deleteCart() {
        BrowserSession.deleteCart();
    }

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
