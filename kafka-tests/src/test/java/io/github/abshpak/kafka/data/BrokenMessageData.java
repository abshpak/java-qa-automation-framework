package io.github.abshpak.kafka.data;

import lombok.Getter;

import java.nio.charset.StandardCharsets;

/**
 * Messages the accounting service cannot store, but must survive.
 */
@Getter
public enum BrokenMessageData {

    NOT_PROTOBUF("не Protobuf", "not-an-order".getBytes(StandardCharsets.UTF_8)),
    EMPTY("пустое сообщение", new byte[0]),
    ORDER_WITHOUT_ADDRESS("заказ без адреса доставки", OrderTestData.newOrder().toBuilder()
            .clearShippingAddress()
            .build()
            .toByteArray());

    private final String description;
    private final byte[] message;

    BrokenMessageData(String description, byte[] message) {
        this.description = description;
        this.message = message;
    }

    /**
     * Shown in the test name.
     */
    @Override
    public String toString() {
        return description;
    }
}
