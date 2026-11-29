package cl.pzdream.backend.model;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Map;

@Converter
public class EspecificacionesConverter implements AttributeConverter<Map<String, String>, String> {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, String>> MAP_TYPE = new TypeReference<>() {};

    @Override
    public String convertToDatabaseColumn(Map<String, String> value) {
        if (value == null) return null;
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("No se pudieron guardar las especificaciones", e);
        }
    }

    @Override
    public Map<String, String> convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) return Map.of();
        try {
            return MAPPER.readValue(value, MAP_TYPE);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("No se pudieron leer las especificaciones", e);
        }
    }
}
