package io.github.abshpak.core.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class JsonMaskerTest {

    private static final Set<String> SENSITIVE_FIELDS = Set.of("password", "token");

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    @DisplayName("Секретное поле маскируется, остальные остаются как были")
    void shouldMaskSensitiveFieldAndKeepOthers() throws Exception {
        // Arrange
        var body = """
                {"email": "user@example.com", "password": "secret"}
                """;

        // Act
        var actual = mapper.readTree(JsonMasker.mask(body, SENSITIVE_FIELDS));

        // Assert
        assertThat(actual.get("password").asText()).isEqualTo(JsonMasker.MASKED_VALUE);
        assertThat(actual.get("email").asText()).isEqualTo("user@example.com");
    }

    @Test
    @DisplayName("Секретные поля маскируются во вложенных объектах и массивах")
    void shouldMaskSensitiveFieldsInNestedObjectsAndArrays() throws Exception {
        // Arrange
        var body = """
                {"data": [{"name": "first", "token": "abc"}]}
                """;

        // Act
        var actual = mapper.readTree(JsonMasker.mask(body, SENSITIVE_FIELDS));

        // Assert
        var item = actual.get("data").get(0);
        assertThat(item.get("token").asText()).isEqualTo(JsonMasker.MASKED_VALUE);
        assertThat(item.get("name").asText()).isEqualTo("first");
    }

    @Test
    @DisplayName("Тело не в формате JSON возвращается без изменений")
    void shouldReturnBodyUnchangedWhenItIsNotJson() {
        // Arrange
        var body = "<html>Server error</html>";

        // Act
        var actual = JsonMasker.mask(body, SENSITIVE_FIELDS);

        // Assert
        assertThat(actual).isEqualTo(body);
    }

    @Test
    @DisplayName("Отсутствующее тело остается отсутствующим")
    void shouldReturnNullWhenBodyIsNull() {
        // Act
        var actual = JsonMasker.mask(null, SENSITIVE_FIELDS);

        // Assert
        assertThat(actual).isNull();
    }
}
