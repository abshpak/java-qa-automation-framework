package io.github.abshpak.kafka.data;

import io.github.abshpak.kafka.contract.Address;
import io.github.abshpak.kafka.contract.CartItem;
import io.github.abshpak.kafka.contract.Money;
import io.github.abshpak.kafka.contract.OrderItem;
import io.github.abshpak.kafka.contract.OrderResult;
import io.github.abshpak.kafka.db.OrderItemEntity;
import io.github.abshpak.kafka.db.ShippingEntity;

import java.util.List;
import java.util.UUID;

/**
 * Orders for tests and the database rows the accounting service must create for them.
 */
public final class OrderTestData {

    private static final String CURRENCY = "USD";

    private OrderTestData() {
    }

    /**
     * An order of two products. Ids are unique, so tests do not affect each other.
     */
    public static OrderResult newOrder() {
        return OrderResult.newBuilder()
                .setOrderId("order-" + UUID.randomUUID())
                .setShippingTrackingId("tracking-" + UUID.randomUUID())
                .setShippingCost(money(8, 990_000_000))
                .setShippingAddress(Address.newBuilder()
                                            .setStreetAddress("Test street 98")
                                            .setCity("Vienna")
                                            .setState("Vienna")
                                            .setCountry("Austria")
                                            .setZipCode("1010"))
                .addItems(item("telescope-id", 1, money(101, 960_000_000)))
                .addItems(item("flashlight-id", 3, money(57, 80_000_000)))
                .build();
    }

    public static List<OrderItemEntity> expectedItemsOf(OrderResult order) {
        return order.getItemsList().stream()
                .map(item -> new OrderItemEntity(
                        order.getOrderId(),
                        item.getItem().getProductId(),
                        item.getItem().getQuantity(),
                        item.getCost().getCurrencyCode(),
                        item.getCost().getUnits(),
                        item.getCost().getNanos()))
                .toList();
    }

    public static ShippingEntity expectedShippingOf(OrderResult order) {
        var cost = order.getShippingCost();
        var address = order.getShippingAddress();
        return new ShippingEntity(
                order.getOrderId(),
                order.getShippingTrackingId(),
                cost.getCurrencyCode(),
                cost.getUnits(),
                cost.getNanos(),
                address.getStreetAddress(),
                address.getCity(),
                address.getState(),
                address.getCountry(),
                address.getZipCode());
    }

    private static OrderItem item(String productId, int quantity, Money cost) {
        return OrderItem.newBuilder()
                .setItem(CartItem.newBuilder()
                                 .setProductId(productId)
                                 .setQuantity(quantity))
                .setCost(cost)
                .build();
    }

    private static Money money(long units, int nanos) {
        return Money.newBuilder()
                .setCurrencyCode(CURRENCY)
                .setUnits(units)
                .setNanos(nanos)
                .build();
    }
}
