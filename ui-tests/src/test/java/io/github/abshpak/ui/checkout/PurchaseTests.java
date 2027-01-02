package io.github.abshpak.ui.checkout;

import io.github.abshpak.ui.BaseUiTest;
import io.github.abshpak.ui.pages.HomePage;
import io.github.abshpak.ui.pages.LoginPage;
import io.github.abshpak.ui.session.BrowserSession;
import io.github.abshpak.ui.steps.CustomerSteps;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.api.data.UsersTestData.registeredCustomer;
import static io.github.abshpak.core.testing.Features.CHECKOUT;
import static io.github.abshpak.ui.data.PurchaseTestData.COUNTRY_CODE;
import static io.github.abshpak.ui.data.PurchaseTestData.HOUSE_NUMBER;
import static io.github.abshpak.ui.data.PurchaseTestData.POSTAL_CODE;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Feature(CHECKOUT)
class PurchaseTests extends BaseUiTest {

    private final CustomerSteps customerSteps = new CustomerSteps();

    // A successful purchase empties the cart itself, this is for a test that failed halfway
    @AfterEach
    void deleteCart() {
        BrowserSession.deleteCart();
    }

    @Test
    @DisplayName("Покупатель оформляет заказ, и счет совпадает с корзиной")
    void shouldCreateInvoiceMatchingCartWhenOrderPlaced() {
        // Arrange
        var credentials = registeredCustomer();
        new LoginPage().openPage().loginAs(credentials).shouldBeOpened();
        var productPage = new HomePage().openPage().firstInStockProductCard().open();
        var expectedName = productPage.getName();
        var expectedPrice = productPage.getUnitPrice();

        // Act
        var checkoutPage = productPage.addToCart().header().shouldHaveCartQuantity(1).openCart();
        var cartTotal = checkoutPage.getCartTotal();
        var invoiceNumber = checkoutPage
                .confirmCart()
                .confirmSignIn()
                .fillAddress(COUNTRY_CODE, POSTAL_CODE, HOUSE_NUMBER)
                .payOnDelivery()
                .getInvoiceNumber();

        // Assert
        checkoutPage.header().shouldHaveEmptyCart();
        var invoice = customerSteps.getInvoice(credentials, invoiceNumber);
        assertSoftly(softly -> {
            softly.assertThat(invoice.getSubtotal()).isEqualByComparingTo(expectedPrice);
            softly.assertThat(invoice.getTotal()).isEqualByComparingTo(cartTotal);
            softly.assertThat(invoice.getInvoiceLines())
                    .extracting(line -> line.getProduct().getName(), line -> line.getQuantity())
                    .containsExactly(tuple(expectedName, 1));
        });
    }
}
