package io.github.abshpak.grpc.data;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Products inserted by {@code db/catalog.sql}: keep both in sync.
 */
@Getter
public enum CatalogProductData {

    TELESCOPE("telescope-id", "Test Telescope", "101.96"),
    BINOCULARS("binoculars-id", "Test Binoculars", "209.95"),
    FLASHLIGHT("flashlight-id", "Test Flashlight", "57.08");

    public static final String MISSING_PRODUCT_ID = "no-such-id";

    private final String id;
    private final String productName;
    private final BigDecimal price;

    CatalogProductData(String id, String productName, String price) {
        this.id = id;
        this.productName = productName;
        this.price = new BigDecimal(price);
    }

    public static List<String> allIds() {
        return Arrays.stream(values())
                .map(CatalogProductData::getId)
                .toList();
    }
}
