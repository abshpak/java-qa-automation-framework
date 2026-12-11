package io.github.abshpak.api.clients;

import io.github.abshpak.api.raw.CartsApiRaw;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;

import static org.springframework.http.HttpStatus.NO_CONTENT;

@RequiredArgsConstructor
public class CartsApiClient {

    private final CartsApiRaw raw;

    @Step("[api] Удалить корзину {cartId}")
    public void deleteCart(String cartId) {
        raw.deleteCartRequest(cartId)
                .then()
                .statusCode(NO_CONTENT.value());
    }
}
