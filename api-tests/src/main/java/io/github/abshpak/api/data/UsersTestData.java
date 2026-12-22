package io.github.abshpak.api.data;

import io.github.abshpak.api.dto.LoginRequestDto;
import io.github.abshpak.core.config.ProjectConfig;
import org.aeonbits.owner.ConfigCache;

import java.util.UUID;

/**
 * Login credentials for tests.
 * <p>
 * Registered users come from environment settings. {@link #unknownUser()} returns
 * a new random email on every call, so negative login tests never lock real accounts.
 */
public final class UsersTestData {

    public static final String BEARER_TOKEN_TYPE = "bearer";
    private static final String UNKNOWN_EMAIL_TEMPLATE = "unknown-%s@example.com";
    private static final String UNKNOWN_PASSWORD = "wrong-password";

    private UsersTestData() {
    }

    public static LoginRequestDto registeredCustomer() {
        var config = ConfigCache.getOrCreate(ProjectConfig.class);
        return LoginRequestDto.builder()
                .email(config.customerEmail())
                .password(config.customerPassword())
                .build();
    }

    /**
     * A second customer, for checks that one customer cannot reach another customer's data.
     */
    public static LoginRequestDto secondRegisteredCustomer() {
        var config = ConfigCache.getOrCreate(ProjectConfig.class);
        return LoginRequestDto.builder()
                .email(config.secondCustomerEmail())
                .password(config.secondCustomerPassword())
                .build();
    }

    public static LoginRequestDto registeredAdmin() {
        var config = ConfigCache.getOrCreate(ProjectConfig.class);
        return LoginRequestDto.builder()
                .email(config.adminEmail())
                .password(config.adminPassword())
                .build();
    }

    public static LoginRequestDto unknownUser() {
        return LoginRequestDto.builder()
                .email(UNKNOWN_EMAIL_TEMPLATE.formatted(UUID.randomUUID()))
                .password(UNKNOWN_PASSWORD)
                .build();
    }
}
