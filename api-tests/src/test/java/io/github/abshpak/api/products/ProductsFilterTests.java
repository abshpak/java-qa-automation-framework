package io.github.abshpak.api.products;

import io.github.abshpak.api.BaseApiTest;
import io.github.abshpak.api.data.PriceRangeData;
import io.github.abshpak.api.data.ProductSortData;
import io.github.abshpak.api.dto.ProductDto;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static io.github.abshpak.core.testing.Features.PRODUCTS;
import static org.assertj.core.api.Assertions.assertThat;

@Feature(PRODUCTS)
class ProductsFilterTests extends BaseApiTest {

    @ParameterizedTest(name = "Каталог сортируется: {0}")
    @EnumSource
    @DisplayName("Каталог сортируется по цене и названию")
    void shouldReturnProductsInRequestedOrder(ProductSortData sort) {
        // Act
        var products = toolshop.products().getProductsSortedBy(sort.getQueryValue()).getData();

        // Assert
        assertThat(products)
                .hasSizeGreaterThan(1)
                .isSortedAccordingTo(sort.getExpectedOrder());
    }

    @ParameterizedTest(name = "Фильтр по цене, {0}")
    @EnumSource
    @DisplayName("Фильтр по цене включает обе границы")
    void shouldIncludeBothBoundariesWhenFilteringByPrice(PriceRangeData range) {
        // Arrange
        var product = anyProduct();
        var minPrice = range.minFor(product.getPrice());
        var maxPrice = range.maxFor(product.getPrice());

        // Act
        var foundProducts = toolshop.products().getProductsInPriceRange(minPrice, maxPrice).getData();

        // Assert
        var productFound = foundProducts.stream()
                .map(ProductDto::getId)
                .anyMatch(product.getId()::equals);
        assertThat(productFound).isEqualTo(range.isProductExpected());
        assertThat(foundProducts)
                .allSatisfy(found -> assertThat(found.getPrice()).isBetween(minPrice, maxPrice));
    }

    @ParameterizedTest(name = "Фильтр по категории {0} возвращает только ее товары")
    @ValueSource(strings = { "pliers", "hammer", "hand-saw" })
    @DisplayName("Фильтр по категории возвращает только ее товары")
    void shouldReturnOnlyCategoryProductsWhenFilteringByCategory(String categorySlug) {
        // Act
        var products = toolshop.products().getProductsInCategory(categorySlug).getData();

        // Assert
        assertThat(products)
                .isNotEmpty()
                .allSatisfy(product -> assertThat(product.getCategory().getSlug()).isEqualTo(categorySlug));
    }

    private ProductDto anyProduct() {
        return toolshop.products().getProducts().getData().getFirst();
    }
}
