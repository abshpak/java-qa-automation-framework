package io.github.abshpak.ui;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.parallel.Isolated;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.Map;

/**
 * Base class for tests of the mobile layout: Chrome emulates a phone.
 */
@Isolated("Phone emulation is set in the Selenide configuration shared by all tests")
public abstract class BaseMobileUiTest extends BaseUiTest {

    private static final String MOBILE_EMULATION = "mobileEmulation";
    // A typical modern phone. Explicit numbers do not depend on the device list of a Chrome version.
    private static final Map<String, Object> PHONE_SCREEN = Map.of(
            "width", 390,
            "height", 844,
            "pixelRatio", 3.0,
            "touch", true);

    @BeforeAll
    static void emulatePhone() {
        Configuration.browserCapabilities = new ChromeOptions()
                .setExperimentalOption(MOBILE_EMULATION, Map.of("deviceMetrics", PHONE_SCREEN));
    }

    // Selenide settings are shared by all test classes, so the next class must get a desktop browser again
    @AfterAll
    static void stopPhoneEmulation() {
        Configuration.browserCapabilities = new MutableCapabilities();
    }
}
