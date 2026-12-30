package io.github.abshpak.core.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * JSON conversion helpers based on Jackson.
 * <p>
 * Conversion errors are rethrown as {@link IllegalStateException} with the offending value in the message.
 */
public final class JsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonUtils() {
    }

    public static String toJson(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot convert object to JSON: " + value, e);
        }
    }
}
