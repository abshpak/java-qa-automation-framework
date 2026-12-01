package io.github.abshpak.api.spec;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record HttpExchangeAttachment(
        int schemaVersion,
        ExchangeRequest request,
        ExchangeResponse response,
        long start,
        long stop) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ExchangeRequest(
            String method,
            String url,
            List<ExchangeHeader> headers,
            ExchangeBody body) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ExchangeResponse(
            int status,
            String statusText,
            List<ExchangeHeader> headers,
            ExchangeBody body) {
    }

    public record ExchangeHeader(String name, String value) {
    }

    public record ExchangeBody(String contentType, String encoding, String value, int size) {
    }
}
