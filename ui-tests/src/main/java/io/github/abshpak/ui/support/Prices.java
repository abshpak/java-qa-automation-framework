package io.github.abshpak.ui.support;

import java.math.BigDecimal;

/**
 * Converts prices displayed in the UI into numbers.
 */
public final class Prices {

    private static final String CURRENCY_SYMBOL = "$";

    private Prices() {
    }

    /**
     * Parses a displayed price such as {@code "$14.15"} or {@code "14.15"}.
     */
    public static BigDecimal parse(String text) {
        return new BigDecimal(text.replace(CURRENCY_SYMBOL, "").trim());
    }
}
