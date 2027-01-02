package io.github.abshpak.core.testing;

/**
 * Names of shared data for {@code @ResourceLock}: classes with the same lock never run at the same time.
 */
public final class Locks {

    /**
     * Cleanup deletes every test brand, including the ones another class is using.
     */
    public static final String BRANDS_DATA = "brands-data";

    /**
     * Toolshop does not guarantee unique invoice numbers for orders placed at the same moment.
     */
    public static final String ORDERS_DATA = "orders-data";

    private Locks() {
    }
}
