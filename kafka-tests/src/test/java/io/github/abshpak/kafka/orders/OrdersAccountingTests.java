package io.github.abshpak.kafka.orders;

import io.github.abshpak.kafka.containers.AccountingStand;
import io.github.abshpak.kafka.db.AccountingDao;
import io.github.abshpak.kafka.producers.OrdersProducer;
import io.github.abshpak.kafka.steps.AccountingSteps;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static io.github.abshpak.core.testing.Features.KAFKA_ORDERS;
import static io.github.abshpak.core.testing.Tags.KAFKA;
import static io.github.abshpak.kafka.containers.AccountingStand.ORDERS_TOPIC;
import static io.github.abshpak.kafka.data.OrderTestData.expectedItemsOf;
import static io.github.abshpak.kafka.data.OrderTestData.expectedShippingOf;
import static io.github.abshpak.kafka.data.OrderTestData.newOrder;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Tag(KAFKA)
@Testcontainers
@Feature(KAFKA_ORDERS)
class OrdersAccountingTests {

    @Container
    private static final AccountingStand STAND = new AccountingStand();

    private static OrdersProducer ordersProducer;
    private static AccountingDao accountingDao;
    private static AccountingSteps accountingSteps;

    @BeforeAll
    static void connectToStand() {
        ordersProducer = new OrdersProducer(STAND.bootstrapServers(), ORDERS_TOPIC);
        accountingDao = new AccountingDao(STAND.jdbcTemplate());
        accountingSteps = new AccountingSteps(accountingDao);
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
        var actualItems = accountingDao.findItems(order.getOrderId());
        var actualShipping = accountingDao.findShipping(order.getOrderId());
        assertSoftly(softly -> {
            softly.assertThat(actualItems).containsExactlyInAnyOrderElementsOf(expectedItemsOf(order));
            softly.assertThat(actualShipping).contains(expectedShippingOf(order));
        });
    }
}
