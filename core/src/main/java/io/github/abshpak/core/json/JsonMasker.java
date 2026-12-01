package io.github.abshpak.core.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;

import java.util.Optional;
import java.util.Set;

public final class JsonMasker {

    public static final String MASKED_VALUE = "***";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonMasker() {
    }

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
            // Тело не JSON (HTML, текст): секретных полей в нем не ищем, отчет не должен ронять тест.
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
