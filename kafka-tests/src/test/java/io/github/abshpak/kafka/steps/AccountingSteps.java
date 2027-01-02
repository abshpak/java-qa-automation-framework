package io.github.abshpak.kafka.steps;

import io.github.abshpak.kafka.contract.OrderResult;
import io.github.abshpak.kafka.db.AccountingDao;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;
import org.awaitility.Durations;

import java.time.Duration;

import static io.github.abshpak.kafka.data.OrderTestData.expectedItemsOf;
import static io.github.abshpak.kafka.data.OrderTestData.expectedShippingOf;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static org.assertj.core.api.SoftAssertions.assertSoftly;
import static org.awaitility.Awaitility.await;

/**
 * Waiting for the accounting service, which processes orders asynchronously.
 */
@RequiredArgsConstructor
public class AccountingSteps {

    private static final Duration PROCESSING_TIMEOUT = Duration.ofSeconds(30);

    private final AccountingDao accountingDao;

    @Step("Дождаться, когда заказ {orderId} появится в базе")
    public void awaitOrderStored(String orderId) {
        // The service saves the whole order in one transaction: if the shipping is there, the items are too
        await("заказ " + orderId + " в базе")
                .atMost(PROCESSING_TIMEOUT)
                .pollInterval(Durations.FIVE_HUNDRED_MILLISECONDS)
                .until(() -> accountingDao.findShipping(orderId).isPresent());
    }


    @Step("Проверить, что товары и доставка в базе совпадают с заказом")
    public void shouldBeStoredExactlyAs(@Param(mode = HIDDEN) OrderResult order) {
        var actualItems = accountingDao.findItems(order.getOrderId());
        var actualShipping = accountingDao.findShipping(order.getOrderId());
        assertSoftly(softly -> {
            softly.assertThat(actualItems).containsExactlyInAnyOrderElementsOf(expectedItemsOf(order));
            softly.assertThat(actualShipping).contains(expectedShippingOf(order));
        });
    }
}
