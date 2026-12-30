package io.github.abshpak.api.data;

import io.github.abshpak.api.dto.ProductDto;

import java.math.BigDecimal;

/**
 * A product and how many of it go into an order.
 */
public record OrderLineData(ProductDto product, int quantity) {

    /**
     * Expected amount for this line: catalog price times quantity.
     */
    public BigDecimal amount() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Shown in the report.
     */
    @Override
    public String toString() {
        return product.getName() + " × " + quantity;
    }
}
