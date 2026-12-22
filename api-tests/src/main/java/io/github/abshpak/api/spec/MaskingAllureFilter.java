package io.github.abshpak.api.spec;

import io.github.abshpak.api.spec.HttpExchangeAttachment.ExchangeBody;
import io.github.abshpak.api.spec.HttpExchangeAttachment.ExchangeHeader;
import io.github.abshpak.api.spec.HttpExchangeAttachment.ExchangeRequest;
import io.github.abshpak.api.spec.HttpExchangeAttachment.ExchangeResponse;
import io.github.abshpak.core.json.JsonMasker;
import io.github.abshpak.core.json.JsonUtils;
import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.Headers;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static java.util.function.Predicate.not;

/**
 * REST Assured filter that attaches each request and response to the Allure report
 * as an "HTTP exchange" with secrets masked.
 * <p>
 * The built-in {@code AllureRestAssured} filter can redact headers but not body
 * fields, so this filter writes the same {@code application/vnd.allure.http+json}
 * attachment itself. Only the report copy is masked; the real request is sent as is.
 */
public class MaskingAllureFilter implements Filter {

    private static final String ATTACHMENT_NAME = "HTTP exchange";
    private static final String ATTACHMENT_TYPE = "application/vnd.allure.http+json";
    private static final int SCHEMA_VERSION = 1;
    private static final String UTF8_ENCODING = "utf8";
    private static final Set<String> SENSITIVE_HEADERS = Set.of("authorization", "cookie", "set-cookie");
    private static final Set<String> SENSITIVE_FIELDS = Set.of("password", "access_token", "refresh_token", "token");
    private static final Set<String> BINARY_CONTENT_TYPES = Set.of("application/pdf", "application/octet-stream");
    private static final String BINARY_BODY_TEMPLATE = "[binary content, %d bytes]";

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        var start = System.currentTimeMillis();
        var response = context.next(requestSpec, responseSpec);
        var stop = System.currentTimeMillis();
        var exchange = new HttpExchangeAttachment(
                SCHEMA_VERSION, toExchangeRequest(requestSpec), toExchangeResponse(response), start, stop);
        Allure.attachment(ATTACHMENT_NAME, ATTACHMENT_TYPE, JsonUtils.toJson(exchange));
        return response;
    }

    private ExchangeRequest toExchangeRequest(FilterableRequestSpecification requestSpec) {
        var body = Optional.ofNullable(requestSpec.<Object>getBody())
                .map(Object::toString)
                .map(value -> toExchangeBody(requestSpec.getContentType(), value))
                .orElse(null);
        return new ExchangeRequest(
                requestSpec.getMethod(), requestSpec.getURI(), toExchangeHeaders(requestSpec.getHeaders()), body);
    }

    private ExchangeResponse toExchangeResponse(Response response) {
        var body = isBinary(response.getContentType())
                ? binaryPlaceholder(response)
                : Optional.ofNullable(response.getBody().asString())
                .filter(not(String::isEmpty))
                .map(value -> toExchangeBody(response.getContentType(), value))
                .orElse(null);
        return new ExchangeResponse(
                response.getStatusCode(), response.getStatusLine(), toExchangeHeaders(response.getHeaders()), body);
    }

    private boolean isBinary(String contentType) {
        return Optional.ofNullable(contentType)
                .map(type -> type.toLowerCase(Locale.ROOT))
                .filter(type -> BINARY_CONTENT_TYPES.stream().anyMatch(type::startsWith))
                .isPresent();
    }

    /**
     * Files such as PDFs are not text: the report gets their size instead of unreadable bytes.
     */
    private ExchangeBody binaryPlaceholder(Response response) {
        var size = response.getBody().asByteArray().length;
        return new ExchangeBody(response.getContentType(), UTF8_ENCODING, BINARY_BODY_TEMPLATE.formatted(size), size);
    }

    private List<ExchangeHeader> toExchangeHeaders(Headers headers) {
        return headers.asList().stream()
                .map(header -> new ExchangeHeader(header.getName(), maskHeaderValue(header.getName(), header.getValue())))
                .toList();
    }

    private String maskHeaderValue(String name, String value) {
        return SENSITIVE_HEADERS.contains(name.toLowerCase(Locale.ROOT)) ? JsonMasker.MASKED_VALUE : value;
    }

    private ExchangeBody toExchangeBody(String contentType, String value) {
        var masked = JsonMasker.mask(value, SENSITIVE_FIELDS);
        return new ExchangeBody(contentType, UTF8_ENCODING, masked, masked.getBytes(StandardCharsets.UTF_8).length);
    }
}
