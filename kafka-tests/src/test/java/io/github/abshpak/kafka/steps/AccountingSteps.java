package io.github.abshpak.kafka.steps;

import io.github.abshpak.kafka.db.AccountingDao;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;
import org.awaitility.Durations;

import java.time.Duration;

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
}
