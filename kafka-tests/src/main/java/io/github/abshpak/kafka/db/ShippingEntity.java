package io.github.abshpak.kafka.db;

/**
 * A row of the {@code accounting.shipping} table.
 */
public record ShippingEntity(
        String orderId,
        String trackingId,
        String currencyCode,
        long costUnits,
        int costNanos,
        String streetAddress,
        String city,
        String state,
        String country,
        String zipCode) {
}
