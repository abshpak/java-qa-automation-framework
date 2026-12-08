package io.github.abshpak.ui;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.github.abshpak.core.config.ProjectConfig;
import io.qameta.allure.selenide.AllureSelenide;
import org.aeonbits.owner.ConfigCache;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

import java.time.Duration;

/**
 * Base class for UI tests.
 * <p>
 * Points Selenide at the UI of the selected environment and uses the same timeout
 * as the API layer. Each test gets a fresh browser session, so cookies and login
 * state never leak between tests.
 */
public abstract class BaseUiTest {

    private static final String BROWSER_SIZE = "1920x1080";
    private static final String ALLURE_LISTENER = "AllureSelenide";
    // Selenide defaults to Gradle's build/ folder; keep its files under Maven's target/
    private static final String SELENIDE_REPORTS_FOLDER = "target/selenide-reports";
    private static final String SELENIDE_DOWNLOADS_FOLDER = "target/selenide-downloads";

    @BeforeAll
    static void configureBrowser() {
        var config = ConfigCache.getOrCreate(ProjectConfig.class);
        Configuration.baseUrl = config.uiBaseUrl();
        Configuration.timeout = Duration.ofSeconds(config.timeoutSeconds()).toMillis();
        Configuration.browserSize = BROWSER_SIZE;
        Configuration.reportsFolder = SELENIDE_REPORTS_FOLDER;
        Configuration.downloadsFolder = SELENIDE_DOWNLOADS_FOLDER;
        SelenideLogger.addListener(ALLURE_LISTENER, new AllureSelenide()
                .screenshots(true)
                .savePageSource(true));
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }
}
