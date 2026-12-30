package io.github.abshpak.core.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;

import java.util.Optional;
import java.util.Set;

/**
 * Masks values of sensitive fields in JSON text, such as passwords and tokens,
 * before HTTP bodies are written to test reports.
 */
public final class JsonMasker {

    public static final String MASKED_VALUE = "***";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonMasker() {
    }

    /**
     * Replaces values of the given fields with {@link #MASKED_VALUE} at any nesting
     * level, including objects inside arrays.
     *
     * @param body            JSON text; text that is not JSON is returned unchanged
     * @param sensitiveFields exact field names to mask
     * @return masked pretty-printed JSON, the original text if it is not JSON,
     * or {@code null} if {@code body} is {@code null}
     */
    public static String mask(String body, Set<String> sensitiveFields) {
        return Optional.ofNullable(body)
                .map(value -> maskJsonOrKeep(value, sensitiveFields))
                .orElse(null);
    }

    private static String maskJsonOrKeep(String body, Set<String> sensitiveFields) {
        try {
            var root = MAPPER.readTree(body);
            if (!root.isContainerNode()) {
                return body;
            }
            maskNode(root, sensitiveFields);
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(root);
        } catch (JsonProcessingException notJson) {
            // Not JSON (HTML or plain text): there are no fields to mask, and a report must not fail a test
            return body;
        }
    }

    private static void maskNode(JsonNode node, Set<String> sensitiveFields) {
        if (node.isArray()) {
            node.forEach(child -> maskNode(child, sensitiveFields));
            return;
        }
        node.properties().forEach(field -> {
            if (sensitiveFields.contains(field.getKey())) {
                field.setValue(TextNode.valueOf(MASKED_VALUE));
            } else {
                maskNode(field.getValue(), sensitiveFields);
            }
        });
    }
}
