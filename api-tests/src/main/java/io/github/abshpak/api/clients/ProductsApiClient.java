package io.github.abshpak.api.clients;

import io.github.abshpak.api.dto.ProductsPageDto;
import io.github.abshpak.api.raw.ProductsApiRaw;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.Map;

import static io.github.abshpak.api.raw.ProductsApiRaw.BETWEEN_PARAM;
import static io.github.abshpak.api.raw.ProductsApiRaw.CATEGORY_SLUG_PARAM;
import static io.github.abshpak.api.raw.ProductsApiRaw.SORT_PARAM;

@RequiredArgsConstructor
public class ProductsApiClient {

    private static final String PRICE_RANGE_TEMPLATE = "price,%s,%s";

    private final ProductsApiRaw raw;

    @Step("[api] Получить страницу каталога товаров")
    public ProductsPageDto getProducts() {
        return raw.getProductsRequest()
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .as(ProductsPageDto.class);
    }

    /**
     * @param sort column and direction, for example {@code price,asc}
     */
    @Step("[api] Получить каталог с сортировкой {sort}")
    public ProductsPageDto getProductsSortedBy(String sort) {
        return getProducts(Map.of(SORT_PARAM, sort));
    }

    @Step("[api] Получить товары с ценой от {minPrice} до {maxPrice}")
    public ProductsPageDto getProductsInPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return getProducts(Map.of(BETWEEN_PARAM, PRICE_RANGE_TEMPLATE.formatted(minPrice, maxPrice)));
    }

    @Step("[api] Получить товары категории {categorySlug}")
    public ProductsPageDto getProductsInCategory(String categorySlug) {
        return getProducts(Map.of(CATEGORY_SLUG_PARAM, categorySlug));
    }

    private ProductsPageDto getProducts(Map<String, String> queryParams) {
        return raw.getProductsRequest(queryParams)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .as(ProductsPageDto.class);
    }
}
