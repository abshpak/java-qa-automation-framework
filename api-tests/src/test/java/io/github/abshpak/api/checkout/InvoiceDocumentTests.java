package io.github.abshpak.api.checkout;

import io.github.abshpak.api.BaseApiTest;
import io.github.abshpak.api.steps.CartSteps;
import io.github.abshpak.core.config.Environments;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static io.github.abshpak.api.data.CheckoutTestData.DOCUMENT_COMPLETED;
import static io.github.abshpak.api.data.CheckoutTestData.DOCUMENT_GENERATION_TIMEOUT;
import static io.github.abshpak.api.data.CheckoutTestData.DOCUMENT_POLL_INTERVAL;
import static io.github.abshpak.api.data.CheckoutTestData.invoiceFor;
import static io.github.abshpak.api.data.CheckoutTestData.orderOf;
import static io.github.abshpak.core.testing.Features.CHECKOUT;
import static io.github.abshpak.core.testing.Tags.DB;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@Tag(DB)
@EnabledIfSystemProperty(
        named = Environments.PROPERTY,
        matches = Environments.LOCAL,
        disabledReason = "Проверки в БД доступны только на локальном стенде: -Denv=local")
@Feature(CHECKOUT)
class InvoiceDocumentTests extends BaseApiTest {

    private final CartSteps cartSteps = new CartSteps(toolshop);

    @AfterEach
    void deleteCreatedCarts() {
        cartSteps.deleteCreatedCarts();
    }

    @Test
    @DisplayName("После оформления заказа фоновая задача формирует документ счета")
    void shouldCompleteInvoiceDocumentInBackgroundWhenInvoiceCreated() {
        // Arrange
        var customer = asCustomer();
        var cartId = cartSteps.createCartWith(orderOf(toolshop.products().getProducts().getData(), 1));
        var request = invoiceFor(cartId, customer.users().getCurrentUser().getAddress());

        // Act
        var invoiceNumber = customer.invoices().createInvoice(request).getInvoiceNumber();

        // Assert
        await("документ счета " + invoiceNumber + " сформирован")
                .atMost(DOCUMENT_GENERATION_TIMEOUT)
                .pollInterval(DOCUMENT_POLL_INTERVAL)
                .untilAsserted(() -> assertThat(toolshop.db().downloads().findInvoiceStatus(invoiceNumber))
                        .hasValue(DOCUMENT_COMPLETED));
    }
}
