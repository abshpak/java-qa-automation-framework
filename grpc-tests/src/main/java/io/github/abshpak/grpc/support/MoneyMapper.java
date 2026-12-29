package io.github.abshpak.grpc.support;

import io.github.abshpak.grpc.contract.Money;

import java.math.BigDecimal;

/**
 * Converts the protobuf money type to {@link BigDecimal}.
 */
public final class MoneyMapper {

    private static final int NANOS_SCALE = 9;

    private MoneyMapper() {
    }

    public static BigDecimal toBigDecimal(Money money) {
        return BigDecimal.valueOf(money.getUnits())
                .add(BigDecimal.valueOf(money.getNanos(), NANOS_SCALE));
    }
}
