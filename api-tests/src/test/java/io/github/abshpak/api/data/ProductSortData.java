package io.github.abshpak.api.data;

import io.github.abshpak.api.dto.ProductDto;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Comparator;

/**
 * Catalog sort orders: the query value and the order the products must come in.
 */
@Getter
@RequiredArgsConstructor
public enum ProductSortData {

    PRICE_ASC("price,asc", "цена по возрастанию", byPrice()),
    PRICE_DESC("price,desc", "цена по убыванию", byPrice().reversed()),
    NAME_ASC("name,asc", "название от A до Z", byName()),
    NAME_DESC("name,desc", "название от Z до A", byName().reversed());

    private final String queryValue;
    private final String description;
    private final Comparator<ProductDto> expectedOrder;

    /**
     * Shown in the test name.
     */
    @Override
    public String toString() {
        return description;
    }

    private static Comparator<ProductDto> byPrice() {
        return Comparator.comparing(ProductDto::getPrice);
    }

    // The database compares names case-insensitively
    private static Comparator<ProductDto> byName() {
        return Comparator.comparing(ProductDto::getName, String.CASE_INSENSITIVE_ORDER);
    }
}
