package io.github.abshpak.api.data;

import io.github.abshpak.api.dto.AddressDto;
import io.github.abshpak.api.dto.InvoiceRequestDto;

import java.util.Map;

/**
 * Checkout data for tests: invoices are billed to the customer's own profile address,
 * which Toolshop's address validation is known to accept.
 */
public final class CheckoutTestData {

    public static final String CASH_ON_DELIVERY = "cash-on-delivery";

    private CheckoutTestData() {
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
