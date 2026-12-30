package io.github.abshpak.api.steps;

import io.github.abshpak.api.data.OrderLineData;
import io.github.abshpak.api.services.ToolshopService;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

import static io.qameta.allure.model.Parameter.Mode.HIDDEN;

/**
 * Cart preparation for API tests.
 * <p>
 * Remembers every cart it creates, because Toolshop keeps a cart even after it becomes an invoice;
 * call {@link #deleteCreatedCarts()} after each test. Carts need no login, so an anonymous service is enough.
 */
@RequiredArgsConstructor
public class CartSteps {

    private final ToolshopService toolshop;
    private final List<String> createdCartIds = new ArrayList<>();

    @Step("Собрать корзину: {order}")
    public String createCartWith(@Param(mode = HIDDEN) List<OrderLineData> order) {
        var cartId = toolshop.carts().createCart().getId();
        createdCartIds.add(cartId);
        order.forEach(line -> toolshop.carts().addItem(cartId, line.product().getId(), line.quantity()));
        return cartId;
    }

    @Step("Удалить корзины, созданные тестом")
    public void deleteCreatedCarts() {
        createdCartIds.forEach(toolshop.carts()::deleteCart);
        createdCartIds.clear();
    }
}
