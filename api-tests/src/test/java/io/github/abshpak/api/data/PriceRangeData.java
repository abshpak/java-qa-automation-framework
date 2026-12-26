package io.github.abshpak.api.data;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * Price ranges around the price of a real product, and whether the filter must return that product.
 * Offsets instead of absolute prices keep the checks valid when the catalog prices change.
 */
public enum PriceRangeData {

    EXACT_PRICE("обе границы равны цене: товар найден", "0.00", "0.00", true),
    FROM_PRICE("нижняя граница равна цене: товар найден", "0.00", "0.10", true),
    UP_TO_PRICE("верхняя граница равна цене: товар найден", "-0.10", "0.00", true),
    ABOVE_PRICE("диапазон на копейку выше цены: товар не найден", "0.01", "0.10", false),
    BELOW_PRICE("диапазон на копейку ниже цены: товар не найден", "-0.10", "-0.01", false);

    private final String description;
    private final BigDecimal minOffset;
    private final BigDecimal maxOffset;
    @Getter
    private final boolean productExpected;

    PriceRangeData(String description, String minOffset, String maxOffset, boolean productExpected) {
        this.description = description;
        this.minOffset = new BigDecimal(minOffset);
        this.maxOffset = new BigDecimal(maxOffset);
        this.productExpected = productExpected;
    }

    public BigDecimal minFor(BigDecimal price) {
        return price.add(minOffset);
    }

    public BigDecimal maxFor(BigDecimal price) {
        return price.add(maxOffset);
    }

    /**
     * Shown in the test name.
     */
    @Override
    public String toString() {
        return description;
    }
}
