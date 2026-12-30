package io.github.abshpak.api.data;

import io.github.abshpak.api.dto.AddressDto;
import io.github.abshpak.api.dto.InvoiceRequestDto;
import io.github.abshpak.api.dto.ProductDto;
import org.assertj.core.groups.Tuple;
import org.awaitility.Durations;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.tuple;

/**
 * Checkout data for tests.
 * <p>
 * Orders are built only from products in stock, because every purchase lowers the stock on a shared
 * stand. Invoices are billed to the customer's own profile address, which Toolshop's address
 * validation is known to accept.
 */
public final class CheckoutTestData {

    private static final String CASH_ON_DELIVERY = "cash-on-delivery";
    public static final String CITY_REQUIRED_MESSAGE = "The billing city field is required.";
    public static final String DOCUMENT_COMPLETED = "COMPLETED";
    public static final String FOREIGN_INVOICE_PDF_DEFECT =
            "https://github.com/testsmith-io/practice-software-testing/issues/866";
    private static final String PDF_SIGNATURE = "%PDF-";

    /**
     * The invoice document is produced by a scheduled job that runs once a minute and then
     * takes up to ~20 seconds, so the worst case is about 80 seconds. Three minutes leave a margin
     * for a slow stand without letting a stuck job hang the build.
     */
    public static final Duration DOCUMENT_GENERATION_TIMEOUT = Duration.ofMinutes(3);
    public static final Duration DOCUMENT_POLL_INTERVAL = Durations.FIVE_SECONDS;

    private CheckoutTestData() {
    }

    /**
     * Bytes every PDF file starts with. A new array on every call, because arrays are mutable.
     */
    public static byte[] pdfSignature() {
        return PDF_SIGNATURE.getBytes(StandardCharsets.US_ASCII);
    }

    /**
     * Builds an order from the first in-stock products of the catalog, one line per quantity.
     */
    public static List<OrderLineData> orderOf(List<ProductDto> catalog, Integer... quantities) {
        var products = catalog.stream()
                .filter(product -> Boolean.TRUE.equals(product.getInStock()))
                .limit(quantities.length)
                .toList();
        Assert.state(products.size() == quantities.length,
                     () -> "Need %d in-stock products on the first catalog page, found %d; reseed the stand"
                             .formatted(quantities.length, products.size()));
        return IntStream.range(0, quantities.length)
                .mapToObj(index -> new OrderLineData(products.get(index), quantities[index]))
                .toList();
    }

    /**
     * Expected order total, calculated independently of the system under test.
     */
    public static BigDecimal totalOf(List<OrderLineData> order) {
        return order.stream()
                .map(OrderLineData::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Expected invoice lines as (product id, quantity) pairs.
     */
    public static List<Tuple> productQuantities(List<OrderLineData> order) {
        return order.stream()
                .map(line -> tuple(line.product().getId(), line.quantity()))
                .toList();
    }

    public static InvoiceRequestDto invoiceFor(String cartId, AddressDto address) {
        return InvoiceRequestDto.builder()
                .cartId(cartId)
                .paymentMethod(CASH_ON_DELIVERY)
                .paymentDetails(Map.of())
                .billingStreet(address.getStreet())
                .billingCity(address.getCity())
                .billingState(address.getState())
                .billingCountry(address.getCountry())
                .billingPostalCode(address.getPostalCode())
                .build();
    }
}
