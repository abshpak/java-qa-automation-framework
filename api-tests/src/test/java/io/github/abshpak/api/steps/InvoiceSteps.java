package io.github.abshpak.api.steps;

import io.github.abshpak.api.services.ToolshopService;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;

import static io.github.abshpak.api.data.CheckoutTestData.DOCUMENT_COMPLETED;
import static io.github.abshpak.api.data.CheckoutTestData.DOCUMENT_GENERATION_TIMEOUT;
import static io.github.abshpak.api.data.CheckoutTestData.DOCUMENT_POLL_INTERVAL;
import static io.github.abshpak.api.data.CheckoutTestData.invoiceFor;
import static io.github.abshpak.api.data.CheckoutTestData.orderOf;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Invoice preparation for API tests: placing an order and waiting for its PDF.
 * <p>
 * Carts are created through {@link CartSteps}, so the test that owns those steps deletes them.
 */
@RequiredArgsConstructor
public class InvoiceSteps {

    private final ToolshopService toolshop;
    private final CartSteps cartSteps;

    /**
     * Places an order of one in-stock product, billed to the customer's profile address.
     *
     * @return the invoice number (INV-...)
     */
    @Step("Оформить заказ из одного товара от имени покупателя")
    public String placeOrderAs(@Param(mode = HIDDEN) ToolshopService customer) {
        var cartId = cartSteps.createCartWith(orderOf(toolshop.products().getProducts().getData(), 1));
        var request = invoiceFor(cartId, customer.users().getCurrentUser().getAddress());
        return customer.invoices().createInvoice(request).getInvoiceNumber();
    }

    @Step("Дождаться, когда фоновая задача сформирует PDF счета {invoiceNumber}")
    public void awaitDocumentCompleted(@Param(mode = HIDDEN) ToolshopService customer, String invoiceNumber) {
        await("PDF счета " + invoiceNumber + " сформирован")
                .atMost(DOCUMENT_GENERATION_TIMEOUT)
                .pollInterval(DOCUMENT_POLL_INTERVAL)
                .untilAsserted(() -> assertThat(customer.invoices().getInvoiceDocumentStatus(invoiceNumber))
                        .isEqualTo(DOCUMENT_COMPLETED));
    }
}
