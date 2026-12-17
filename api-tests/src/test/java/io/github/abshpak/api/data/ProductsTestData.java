package io.github.abshpak.api.data;

import io.github.abshpak.api.dto.ProductDto;
import io.github.abshpak.api.dto.ProductsPageDto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Product data for stubbed responses and shared constants of the products API.
 */
public final class ProductsTestData {

    public static final int FIRST_PAGE = 1;
    public static final String MISSING_PRODUCT_ID = "no-such-id";

    private static final String STUB_PRODUCT_ID = "stub-id";
    private static final String STUB_PRODUCT_NAME = "Stub Hammer";
    private static final BigDecimal STUB_PRODUCT_PRICE = new BigDecimal("12.50");

    private ProductsTestData() {
    }

    public static ProductDto stubProduct() {
        return ProductDto.builder()
                .id(STUB_PRODUCT_ID)
                .name(STUB_PRODUCT_NAME)
                .price(STUB_PRODUCT_PRICE)
                .inStock(true)
                .build();
    }

    public static ProductsPageDto firstPageOf(ProductDto... products) {
        return ProductsPageDto.builder()
                .currentPage(FIRST_PAGE)
                .data(List.of(products))
                .build();
    }
}
