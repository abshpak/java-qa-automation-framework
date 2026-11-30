package io.github.abshpak.api.spec;

import io.qameta.allure.restassured.AllureRestAssured;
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
                .addFilter(new AllureRestAssured());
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
                                   .enableLoggingOfRequestAndResponseIfValidationFails());
    }
}
