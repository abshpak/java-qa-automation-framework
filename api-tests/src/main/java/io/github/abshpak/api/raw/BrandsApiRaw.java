package io.github.abshpak.api.raw;

import io.github.abshpak.api.dto.BrandRequestDto;
import io.github.abshpak.api.spec.ToolshopSpecProvider;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import lombok.RequiredArgsConstructor;

import static io.restassured.RestAssured.given;

@RequiredArgsConstructor
public class BrandsApiRaw {

    private static final String BRANDS_PATH = "/brands";
    private static final String BRAND_BY_ID_PATH = "/brands/{brandId}";

    private final ToolshopSpecProvider spec;

    @Step("[api] Отправить запрос POST " + BRANDS_PATH)
    public Response postBrandRequest(BrandRequestDto body) {
        return given()
                .spec(spec.request())
                .body(body)
                .when()
                .post(BRANDS_PATH);
    }

    @Step("[api] Отправить запрос GET " + BRANDS_PATH)
    public Response getBrandsRequest() {
        return given()
                .spec(spec.request())
                .when()
                .get(BRANDS_PATH);
    }

    @Step("[api] Отправить запрос GET " + BRAND_BY_ID_PATH)
    public Response getBrandRequest(String brandId) {
        return given()
                .spec(spec.request())
                .when()
                .get(BRAND_BY_ID_PATH, brandId);
    }

    @Step("[api] Отправить запрос PUT " + BRAND_BY_ID_PATH)
    public Response putBrandRequest(String brandId, BrandRequestDto body) {
        return given()
                .spec(spec.request())
                .body(body)
                .when()
                .put(BRAND_BY_ID_PATH, brandId);
    }

    @Step("[api] Отправить запрос DELETE " + BRAND_BY_ID_PATH)
    public Response deleteBrandRequest(String brandId) {
        return given()
                .spec(spec.request())
                .when()
                .delete(BRAND_BY_ID_PATH, brandId);
    }
}
