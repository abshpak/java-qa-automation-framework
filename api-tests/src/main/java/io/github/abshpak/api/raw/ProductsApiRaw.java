package io.github.abshpak.api.raw;

import io.github.abshpak.api.spec.ToolshopSpecProvider;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import lombok.RequiredArgsConstructor;

import static io.restassured.RestAssured.given;

@RequiredArgsConstructor
public class ProductsApiRaw {

    public static final String PRODUCTS_PATH = "/products";

    private final ToolshopSpecProvider spec;

    @Step("[api] Отправить запрос GET " + PRODUCTS_PATH)
    public Response getProductsRequest() {
        return given()
                .spec(spec.request())
                .when()
                .get(PRODUCTS_PATH);
    }
}
