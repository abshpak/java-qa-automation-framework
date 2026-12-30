package io.github.abshpak.api.raw;

import io.github.abshpak.api.dto.CartItemRequestDto;
import io.github.abshpak.api.spec.ToolshopSpecProvider;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import lombok.RequiredArgsConstructor;

import static io.restassured.RestAssured.given;

@RequiredArgsConstructor
public class CartsApiRaw {

    private static final String CARTS_PATH = "/carts";
    private static final String CART_BY_ID_PATH = "/carts/{cartId}";

    private final ToolshopSpecProvider spec;

    @Step("[api] Отправить запрос POST " + CARTS_PATH)
    public Response postCartRequest() {
        return given()
                .spec(spec.request())
                .when()
                .post(CARTS_PATH);
    }

    @Step("[api] Отправить запрос POST " + CART_BY_ID_PATH)
    public Response postCartItemRequest(String cartId, CartItemRequestDto item) {
        return given()
                .spec(spec.request())
                .body(item)
                .when()
                .post(CART_BY_ID_PATH, cartId);
    }

    @Step("[api] Отправить запрос DELETE " + CART_BY_ID_PATH)
    public Response deleteCartRequest(String cartId) {
        return given()
                .spec(spec.request())
                .when()
                .delete(CART_BY_ID_PATH, cartId);
    }
}
