package io.github.abshpak.api.spec;

import io.github.abshpak.core.config.ProjectConfig;

import java.time.Duration;

import static java.time.Duration.ofSeconds;

/**
 * Connection settings for the Toolshop API: base URL and timeout.
 * <p>
 * Tests can create their own instance, for example with a WireMock URL,
 * to point the HTTP layer at a stub without changing project settings.
 */
public record ApiSettings(String baseUrl, Duration timeout) {

    public static ApiSettings from(ProjectConfig config) {
        return new ApiSettings(config.apiBaseUrl(), ofSeconds(config.timeoutSeconds()));
    }
}
