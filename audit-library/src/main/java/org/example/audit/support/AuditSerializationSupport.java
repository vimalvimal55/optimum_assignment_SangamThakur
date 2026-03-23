package org.example.audit.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;

public class AuditSerializationSupport {

    private static final String EMPTY_JSON_ARRAY = "[]";

    private final ObjectMapper objectMapper;

    public AuditSerializationSupport(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String serializeMethodArguments(Object[] methodArguments) {
        if (methodArguments == null || methodArguments.length == 0) {
            return EMPTY_JSON_ARRAY;
        }
        return serializeValue(Arrays.asList(methodArguments));
    }

    public String serializeValue(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            return AuditConstants.SERIALIZATION_FALLBACK_PREFIX + value;
        }
    }
}
