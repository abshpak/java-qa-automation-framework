package io.github.abshpak.api.spec;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

import static io.restassured.config.HttpClientConfig.httpClientConfig;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;

/**
 * Builds the shared REST Assured request specification for the Toolshop API.
 * <p>
 * Settings live in the specification rather than in global {@code RestAssured}
 * state: the base URL and timeouts come from {@link ApiSettings}, request and
 * response are printed to the console only when a validation fails, and every
 * exchange is attached to the Allure report with secrets masked by
 * {@link MaskingAllureFilter}.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class ToolshopSpecProvider {

    private static final String BEARER_PREFIX = "Bearer ";

    private final ApiSettings settings;
    private final String token;

    public ToolshopSpecProvider(ApiSettings settings) {
        this(settings, null);
    }

    public ToolshopSpecProvider withToken(String token) {
        return new ToolshopSpecProvider(settings, token);
    }

    public RequestSpecification request() {
        var builder = new RequestSpecBuilder()
                .setBaseUri(settings.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setConfig(restAssuredConfig())
                .addFilter(new MaskingAllureFilter());
        Optional.ofNullable(token)
                .ifPresent(value -> builder.addHeader(AUTHORIZATION, BEARER_PREFIX + value));
        return builder.build();
    }

    private RestAssuredConfig restAssuredConfig() {
        return RestAssuredConfig.config()
                .httpClient(httpClientConfig()
                                    .connectTimeout(settings.timeout())
                                    .readTimeout(settings.timeout()))
                .logConfig(LogConfig.logConfig()
                                   .enableLoggingOfRequestAndResponseIfValidationFails()
                                   // CI logs of a public repository are public: never print the token
                                   .blacklistHeader(AUTHORIZATION));
    }
}
