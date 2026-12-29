package io.github.abshpak.grpc.catalog;

import io.github.abshpak.grpc.channels.GrpcChannels;
import io.github.abshpak.grpc.clients.ProductCatalogClient;
import io.github.abshpak.grpc.containers.ProductCatalogStand;
import io.github.abshpak.grpc.contract.Product;
import io.github.abshpak.grpc.data.CatalogProductData;
import io.github.abshpak.grpc.data.CatalogSearchData;
import io.github.abshpak.grpc.db.CatalogProductsDao;
import io.grpc.ManagedChannel;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static io.github.abshpak.core.testing.Features.GRPC_CATALOG;
import static io.github.abshpak.core.testing.Tags.GRPC;
import static io.github.abshpak.grpc.data.CatalogProductData.MISSING_PRODUCT_ID;
import static io.github.abshpak.grpc.data.CatalogProductData.TELESCOPE;
import static io.github.abshpak.grpc.support.MoneyMapper.toBigDecimal;
import static io.grpc.Status.Code.NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Tag(GRPC)
@Testcontainers
@Feature(GRPC_CATALOG)
class ProductCatalogTests {

    @Container
    private static final ProductCatalogStand STAND = new ProductCatalogStand();

    private static ManagedChannel channel;
    private static ProductCatalogClient catalog;
    private static CatalogProductsDao productsDao;

    @BeforeAll
    static void connectToStand() {
        channel = GrpcChannels.plaintext(STAND.host(), STAND.port());
        catalog = new ProductCatalogClient(channel);
        productsDao = new CatalogProductsDao(STAND.jdbcTemplate());
    }

    @AfterAll
    static void closeChannel() {
        channel.shutdownNow();
    }

    @Test
    @DisplayName("Товар по id возвращается с названием и ценой из базы")
    void shouldReturnProductWhenIdExists() {
        // Act
        var product = catalog.getProduct(TELESCOPE.getId());

        // Assert
        assertSoftly(softly -> {
            softly.assertThat(product.getId()).isEqualTo(TELESCOPE.getId());
            softly.assertThat(product.getName()).isEqualTo(TELESCOPE.getProductName());
            softly.assertThat(toBigDecimal(product.getPriceUsd())).isEqualByComparingTo(TELESCOPE.getPrice());
        });
    }

    @ParameterizedTest(name = "({0})")
    @EnumSource
    @DisplayName("Ответ сервиса совпадает с записью в базе")
    void shouldReturnSameDataAsDatabaseWhenProductRequested(CatalogProductData productData) {
        // Arrange
        var expectedRow = productsDao.findById(productData.getId()).orElseThrow();

        // Act
        var product = catalog.getProduct(productData.getId());

        // Assert
        assertSoftly(softly -> {
            softly.assertThat(product.getId()).isEqualTo(expectedRow.id());
            softly.assertThat(product.getName()).isEqualTo(expectedRow.name());
            softly.assertThat(product.getDescription()).isEqualTo(expectedRow.description());
            softly.assertThat(product.getPriceUsd().getCurrencyCode()).isEqualTo(expectedRow.currencyCode());
            softly.assertThat(product.getPriceUsd().getUnits()).isEqualTo(expectedRow.priceUnits());
            softly.assertThat(product.getPriceUsd().getNanos()).isEqualTo(expectedRow.priceNanos());
        });
    }

    @Test
    @DisplayName("Для несуществующего товара возвращается NOT_FOUND")
    void shouldReturnNotFoundWhenProductDoesNotExist() {
        // Act
        var actualCode = catalog.getProductStatusCode(MISSING_PRODUCT_ID);

        // Assert
        assertThat(actualCode).isEqualTo(NOT_FOUND);
    }

    @ParameterizedTest(name = "({0})")
    @EnumSource
    @DisplayName("Поиск возвращает только подходящие товары")
    void shouldReturnMatchingProductsWhenSearching(CatalogSearchData search) {
        // Act
        var foundProducts = catalog.searchProducts(search.getQuery());

        // Assert
        assertThat(foundProducts)
                .extracting(Product::getId)
                .containsExactlyInAnyOrderElementsOf(search.getExpectedIds());
    }

    @Test
    @DisplayName("Список содержит все товары из базы")
    void shouldReturnAllProductsWhenListRequested() {
        // Act
        var products = catalog.listProducts();

        // Assert
        assertThat(products)
                .extracting(Product::getId)
                .containsExactlyInAnyOrderElementsOf(CatalogProductData.allIds());
    }
}
