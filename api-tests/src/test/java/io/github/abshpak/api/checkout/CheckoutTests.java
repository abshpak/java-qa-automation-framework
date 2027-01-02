package io.github.abshpak.api.checkout;

import io.github.abshpak.api.BaseApiTest;
import io.github.abshpak.api.dto.InvoiceLineDto;
import io.github.abshpak.api.steps.CartSteps;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import static io.github.abshpak.api.data.CheckoutTestData.CITY_REQUIRED_MESSAGE;
import static io.github.abshpak.api.data.CheckoutTestData.invoiceFor;
import static io.github.abshpak.api.data.CheckoutTestData.orderOf;
import static io.github.abshpak.api.data.CheckoutTestData.productQuantities;
import static io.github.abshpak.api.data.CheckoutTestData.totalOf;
import static io.github.abshpak.core.testing.Features.CHECKOUT;
import static io.github.abshpak.core.testing.Locks.ORDERS_DATA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Feature(CHECKOUT)
@ResourceLock(ORDERS_DATA)
class CheckoutTests extends BaseApiTest {

    private final CartSteps cartSteps = new CartSteps(toolshop);

    @AfterEach
    void deleteCreatedCarts() {
        cartSteps.deleteCreatedCarts();
    }

    @Test
    @DisplayName("Сумма счета равна сумме позиций корзины по ценам каталога")
    void shouldCalculateTotalFromCatalogPricesWhenInvoiceCreated() {
        // Arrange
        var customer = asCustomer();
        var order = orderOf(toolshop.products().getProducts().getData(), 2, 1);
        var cartId = cartSteps.createCartWith(order);
        var request = invoiceFor(cartId, customer.users().getCurrentUser().getAddress());

        // Act
        var invoiceId = customer.invoices().createInvoice(request).getId();
        var invoice = customer.invoices().getInvoice(invoiceId);

        // Assert
        assertSoftly(softly -> {
            softly.assertThat(invoice.getSubtotal()).isEqualByComparingTo(totalOf(order));
            softly.assertThat(invoice.getTotal()).isEqualByComparingTo(totalOf(order));
            softly.assertThat(invoice.getInvoiceLines())
                    .extracting(InvoiceLineDto::getProductId, InvoiceLineDto::getQuantity)
                    .containsExactlyInAnyOrderElementsOf(productQuantities(order));
        });
    }

    @Test
    @DisplayName("Счет не оформляется без города в адресе")
    void shouldRejectInvoiceWhenBillingCityIsMissing() {
        // Arrange
        var customer = asCustomer();
        var cartId = cartSteps.createCartWith(orderOf(toolshop.products().getProducts().getData(), 1));
        var request = invoiceFor(cartId, customer.users().getCurrentUser().getAddress()).toBuilder()
                .billingCity(null)
                .build();

        // Act
        var errors = customer.invoices().createInvoiceUnprocessable(request);

        // Assert
        assertThat(errors.getBillingCity()).containsExactly(CITY_REQUIRED_MESSAGE);
    }
}
