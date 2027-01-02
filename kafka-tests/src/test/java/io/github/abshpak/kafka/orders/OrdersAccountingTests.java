package io.github.abshpak.kafka.orders;

import io.github.abshpak.kafka.containers.AccountingStand;
import io.github.abshpak.kafka.data.BrokenMessageData;
import io.github.abshpak.kafka.db.AccountingDao;
import io.github.abshpak.kafka.producers.OrdersProducer;
import io.github.abshpak.kafka.steps.AccountingSteps;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static io.github.abshpak.core.testing.Features.KAFKA_ORDERS;
import static io.github.abshpak.core.testing.Tags.KAFKA;
import static io.github.abshpak.kafka.containers.AccountingStand.ORDERS_TOPIC;
import static io.github.abshpak.kafka.data.OrderTestData.newOrder;

@Tag(KAFKA)
@Testcontainers
@Feature(KAFKA_ORDERS)
class OrdersAccountingTests {

    @Container
    private static final AccountingStand STAND = new AccountingStand();

    private static OrdersProducer ordersProducer;
    private static AccountingSteps accountingSteps;

    @BeforeAll
    static void connectToStand() {
        ordersProducer = new OrdersProducer(STAND.bootstrapServers(), ORDERS_TOPIC);
        accountingSteps = new AccountingSteps(new AccountingDao(STAND.jdbcTemplate()));
    }

    @AfterAll
    static void closeProducer() {
        ordersProducer.close();
    }

    @Test
    @DisplayName("Заказ из Kafka сохраняется в базе с товарами и доставкой")
    void shouldStoreOrderWhenMessageReceived() {
        // Arrange
        var order = newOrder();

        // Act
        ordersProducer.sendOrder(order);
        accountingSteps.awaitOrderStored(order.getOrderId());

        // Assert
        accountingSteps.shouldBeStoredExactlyAs(order);
    }


    @Test
    @DisplayName("Повторно полученный заказ не меняет запись в базе")
    void shouldKeepSingleOrderWhenMessageReceivedTwice() {
        // Arrange
        var order = newOrder();
        var nextOrder = newOrder();
        ordersProducer.sendOrder(order);

        // Act
        ordersProducer.sendOrder(order);
        // Messages are read in order: when the next order is stored, the duplicate has been processed
        ordersProducer.sendOrder(nextOrder);
        accountingSteps.awaitOrderStored(nextOrder.getOrderId());

        // Assert
        accountingSteps.shouldBeStoredExactlyAs(order);
    }

    @ParameterizedTest(name = "({0})")
    @EnumSource
    @DisplayName("Битое сообщение не останавливает обработку следующего заказа")
    void shouldStoreNextOrderWhenBrokenMessageReceived(BrokenMessageData brokenMessage) {
        // Arrange
        var nextOrder = newOrder();

        // Act
        ordersProducer.sendBrokenMessage(brokenMessage.getMessage());
        ordersProducer.sendOrder(nextOrder);
        accountingSteps.awaitOrderStored(nextOrder.getOrderId());

        // Assert
        accountingSteps.shouldBeStoredExactlyAs(nextOrder);
    }
}
