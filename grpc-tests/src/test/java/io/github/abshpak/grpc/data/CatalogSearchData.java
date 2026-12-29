package io.github.abshpak.grpc.data;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

import static io.github.abshpak.grpc.data.CatalogProductData.BINOCULARS;
import static io.github.abshpak.grpc.data.CatalogProductData.FLASHLIGHT;
import static io.github.abshpak.grpc.data.CatalogProductData.TELESCOPE;

/**
 * Search queries and the products the catalog must find for each of them.
 */
@Getter
public enum CatalogSearchData {

    BY_NAME("по названию", "Telescope", TELESCOPE),
    IGNORING_CASE("без учета регистра", "tELESCOPE", TELESCOPE),
    BY_DESCRIPTION("по описанию", "hiking", BINOCULARS),
    SEVERAL_MATCHES("несколько совпадений", "Test", TELESCOPE, BINOCULARS, FLASHLIGHT),
    NO_MATCHES("нет совпадений", "no-such-product");

    private final String description;
    private final String query;
    private final List<String> expectedIds;

    CatalogSearchData(String description, String query, CatalogProductData... expectedProducts) {
        this.description = description;
        this.query = query;
        this.expectedIds = Arrays.stream(expectedProducts)
                .map(CatalogProductData::getId)
                .toList();
    }

    /**
     * Shown in the test name.
     */
    @Override
    public String toString() {
        return description;
    }
}
