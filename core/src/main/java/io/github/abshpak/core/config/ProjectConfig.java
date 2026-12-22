package io.github.abshpak.core.config;

import org.aeonbits.owner.Config;

/**
 * Project settings for the selected test environment.
 * <p>
 * Sources are merged in priority order: JVM system properties first
 * (e.g. {@code -Dapi.base.url=...}), then {@code config/<env>.properties},
 * where {@code env} comes from the {@code -Denv} system property.
 * A value passed on the command line therefore always wins over the file.
 */
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "classpath:config/${env}.properties"
})
public interface ProjectConfig extends Config {

    String API_BASE_URL_KEY = "api.base.url";
    String UI_BASE_URL_KEY = "ui.base.url";
    String TIMEOUT_SECONDS_KEY = "timeout.seconds";
    String DEFAULT_TIMEOUT_SECONDS = "10";
    String DB_URL_KEY = "db.url";
    String DB_USERNAME_KEY = "db.username";
    String DB_PASSWORD_KEY = "db.password";
    String CUSTOMER_EMAIL_KEY = "customer.email";
    String CUSTOMER_PASSWORD_KEY = "customer.password";
    String ADMIN_EMAIL_KEY = "admin.email";
    String ADMIN_PASSWORD_KEY = "admin.password";
    String SECOND_CUSTOMER_EMAIL_KEY = "second.customer.email";
    String SECOND_CUSTOMER_PASSWORD_KEY = "second.customer.password";

    @Key(API_BASE_URL_KEY)
    String apiBaseUrl();

    @Key(UI_BASE_URL_KEY)
    String uiBaseUrl();

    @Key(TIMEOUT_SECONDS_KEY)
    @DefaultValue(DEFAULT_TIMEOUT_SECONDS)
    int timeoutSeconds();

    @Key(DB_URL_KEY)
    String dbUrl();

    @Key(DB_USERNAME_KEY)
    String dbUsername();

    @Key(DB_PASSWORD_KEY)
    String dbPassword();

    @Key(CUSTOMER_EMAIL_KEY)
    String customerEmail();

    @Key(CUSTOMER_PASSWORD_KEY)
    String customerPassword();

    @Key(ADMIN_EMAIL_KEY)
    String adminEmail();

    @Key(ADMIN_PASSWORD_KEY)
    String adminPassword();

    @Key(SECOND_CUSTOMER_EMAIL_KEY)
    String secondCustomerEmail();

    @Key(SECOND_CUSTOMER_PASSWORD_KEY)
    String secondCustomerPassword();
}
