package io.github.abshpak.grpc.db;

/**
 * A row of the {@code catalog.products} table.
 */
public record CatalogProductEntity(
        String id,
        String name,
        String description,
        String currencyCode,
        long priceUnits,
        int priceNanos) {
}
