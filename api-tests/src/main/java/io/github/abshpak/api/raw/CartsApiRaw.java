package io.github.abshpak.api.raw;

import io.github.abshpak.api.spec.ToolshopSpecProvider;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import lombok.RequiredArgsConstructor;

import static io.restassured.RestAssured.given;

@RequiredArgsConstructor
public class CartsApiRaw {

    public static final String CART_BY_ID_PATH = "/carts/{cartId}";

    private final ToolshopSpecProvider spec;

    @Step("[api] Отправить запрос DELETE " + CART_BY_ID_PATH)
    public Response deleteCartRequest(String cartId) {
        return given()
                .spec(spec.request())
                .when()
                .delete(CART_BY_ID_PATH, cartId);
    }
}
