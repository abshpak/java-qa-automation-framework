package io.github.abshpak.api.raw;

import io.github.abshpak.api.spec.ToolshopSpecProvider;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import static io.restassured.RestAssured.given;

@RequiredArgsConstructor
public class ProductsApiRaw {

    public static final String PRODUCTS_PATH = "/products";
    public static final String SORT_PARAM = "sort";
    public static final String BETWEEN_PARAM = "between";
    public static final String CATEGORY_SLUG_PARAM = "by_category_slug";
    
    private final ToolshopSpecProvider spec;

    @Step("[api] Отправить запрос GET " + PRODUCTS_PATH)
    public Response getProductsRequest() {
        return given()
                .spec(spec.request())
                .when()
                .get(PRODUCTS_PATH);
    }

    @Step("[api] Отправить запрос GET " + PRODUCTS_PATH + " с параметрами {queryParams}")
    public Response getProductsRequest(Map<String, String> queryParams) {
        return given()
                .spec(spec.request())
                .queryParams(queryParams)
                .when()
                .get(PRODUCTS_PATH);
    }
}
