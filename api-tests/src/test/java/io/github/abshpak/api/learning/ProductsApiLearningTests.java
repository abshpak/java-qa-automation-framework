package io.github.abshpak.api.learning;

import io.github.abshpak.api.dto.ProductsPageDto;
import io.github.abshpak.core.config.ProjectConfig;
import io.qameta.allure.Feature;
import io.restassured.http.ContentType;
import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.github.abshpak.api.data.ProductsTestData.FIRST_PAGE;
import static io.github.abshpak.api.raw.ProductsApiRaw.PRODUCTS_PATH;
import static io.github.abshpak.core.testing.Tags.LEARNING;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;
import static org.springframework.http.HttpStatus.OK;

/**
 * Learning example: REST Assured used directly, without the framework layers.
 * Compare this raw given/when/then request with
 * {@link io.github.abshpak.api.products.ProductsCatalogTests},
 * where the same request goes through the service, the client and the raw request class.
 * Regular tests never use REST Assured directly.
 */
@Tag(LEARNING)
@Feature(LEARNING)
class ProductsApiLearningTests {

    private final ProjectConfig config = ConfigFactory.create(ProjectConfig.class);

    @Test
    @DisplayName("API возвращает непустой список товаров")
    void shouldReturnProductsWhenRequestingProductList() {
        given()
                .baseUri(config.apiBaseUrl())
                .log().all()
                .when()
                .get(PRODUCTS_PATH)
                .then()
                .log().all()
                .statusCode(OK.value())
                .contentType(ContentType.JSON)
                .body("data", not(empty()));
    }

    @Test
    @DisplayName("Ответ со списком товаров превращается в объекты")
    void shouldMapProductListToDtoWhenRequestingProducts() {
        // Act
        var productsPage = given()
                .baseUri(config.apiBaseUrl())
                .when()
                .get(PRODUCTS_PATH)
                .then()
                .statusCode(OK.value())
                .extract()
                .as(ProductsPageDto.class);

        // Assert
        assertThat(productsPage.getCurrentPage()).isEqualTo(FIRST_PAGE);
        assertThat(productsPage.getData())
                .isNotEmpty()
                .allSatisfy(product -> {
                    assertThat(product.getId()).isNotBlank();
                    assertThat(product.getPrice()).isPositive();
                });
    }
}
