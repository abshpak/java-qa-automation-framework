package io.github.abshpak.kafka.db;

/**
 * A row of the {@code accounting.orderitem} table.
 */
public record OrderItemEntity(
        String orderId,
        String productId,
        int quantity,
        String currencyCode,
        long costUnits,
        int costNanos) {
}
