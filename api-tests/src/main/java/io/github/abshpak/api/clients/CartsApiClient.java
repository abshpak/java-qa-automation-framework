package io.github.abshpak.api.clients;

import io.github.abshpak.api.dto.CartDto;
import io.github.abshpak.api.dto.CartItemRequestDto;
import io.github.abshpak.api.raw.CartsApiRaw;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.http.HttpStatus.OK;

@RequiredArgsConstructor
public class CartsApiClient {

    private final CartsApiRaw raw;

    @Step("[api] Создать корзину")
    public CartDto createCart() {
        return raw.postCartRequest()
                .then()
                .statusCode(CREATED.value())
                .extract()
                .as(CartDto.class);
    }

    @Step("[api] Добавить в корзину {cartId} товар {productId} × {quantity}")
    public void addItem(String cartId, String productId, int quantity) {
        var item = CartItemRequestDto.builder()
                .productId(productId)
                .quantity(quantity)
                .build();
        raw.postCartItemRequest(cartId, item)
                .then()
                .statusCode(OK.value());
    }

    @Step("[api] Удалить корзину {cartId}")
    public void deleteCart(String cartId) {
        raw.deleteCartRequest(cartId)
                .then()
                .statusCode(NO_CONTENT.value());
    }
}
