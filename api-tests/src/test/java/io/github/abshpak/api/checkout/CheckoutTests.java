package io.github.abshpak.api.checkout;

import io.github.abshpak.api.BaseApiTest;
import io.github.abshpak.api.data.OrderLineData;
import io.github.abshpak.api.dto.InvoiceLineDto;
import io.github.abshpak.api.services.ToolshopService;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static io.github.abshpak.api.data.CheckoutTestData.invoiceFor;
import static io.github.abshpak.core.testing.Features.CHECKOUT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Feature(CHECKOUT)
class CheckoutTests extends BaseApiTest {

    private static final List<Integer> TWO_LINES = List.of(2, 1);
    private static final List<Integer> ONE_LINE = List.of(1);
    private static final String CITY_REQUIRED_MESSAGE = "The billing city field is required.";

    // Toolshop keeps a cart even after it becomes an invoice, so every test cart is deleted
    private final List<String> cartsToDelete = new ArrayList<>();

    @AfterEach
    void deleteLeftoverCarts() {
        cartsToDelete.forEach(toolshop.carts()::deleteCart);
    }

    @Test
    @DisplayName("Сумма счета равна сумме позиций корзины по ценам каталога")
    void shouldCalculateInvoiceTotalFromCatalogPrices() {
        // Arrange
        var customer = asCustomer();
        var address = customer.users().getCurrentUser().getAddress();
        var orderLines = orderOfInStockProducts(TWO_LINES);
        var cartId = cartWith(customer, orderLines);
        var expectedTotal = orderLines.stream()
                .map(OrderLineData::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var expectedLines = orderLines.stream()
                .map(line -> tuple(line.product().getId(), line.quantity()))
                .toList();

        // Act
        var invoiceId = customer.invoices().createInvoice(invoiceFor(cartId, address)).getId();
        var invoice = customer.invoices().getInvoice(invoiceId);

        // Assert
        assertSoftly(softly -> {
            softly.assertThat(invoice.getSubtotal()).isEqualByComparingTo(expectedTotal);
            softly.assertThat(invoice.getTotal()).isEqualByComparingTo(expectedTotal);
            softly.assertThat(invoice.getInvoiceLines())
                    .extracting(InvoiceLineDto::getProductId, InvoiceLineDto::getQuantity)
                    .containsExactlyInAnyOrderElementsOf(expectedLines);
        });
    }

    @Test
    @DisplayName("Счёт не оформляется без города в адресе")
    void shouldRejectInvoiceWhenBillingCityIsMissing() {
        // Arrange
        var customer = asCustomer();
        var address = customer.users().getCurrentUser().getAddress();
        var cartId = cartWith(customer, orderOfInStockProducts(ONE_LINE));
        var request = invoiceFor(cartId, address).toBuilder()
                .billingCity(null)
                .build();

        // Act
        var errors = customer.invoices().createInvoiceUnprocessable(request);

        // Assert
        assertThat(errors.getBillingCity()).containsExactly(CITY_REQUIRED_MESSAGE);
    }

    private List<OrderLineData> orderOfInStockProducts(List<Integer> quantities) {
        var products = toolshop.products().getProducts().getData().stream()
                .filter(product -> Boolean.TRUE.equals(product.getInStock()))
                .limit(quantities.size())
                .toList();
        assertThat(products)
                .as("In-stock products on the first catalog page; reseed the stand if there are too few")
                .hasSize(quantities.size());
        return IntStream.range(0, quantities.size())
                .mapToObj(index -> new OrderLineData(products.get(index), quantities.get(index)))
                .toList();
    }

    private String cartWith(ToolshopService customer, List<OrderLineData> lines) {
        var cartId = customer.carts().createCart().getId();
        cartsToDelete.add(cartId);
        lines.forEach(line -> customer.carts().addItem(cartId, line.product().getId(), line.quantity()));
        return cartId;
    }
}
