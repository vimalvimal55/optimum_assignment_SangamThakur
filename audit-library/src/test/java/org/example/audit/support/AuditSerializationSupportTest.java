package org.example.audit.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class AuditSerializationSupportTest {

    @Test
    void serializeArgumentsShouldHandleNullArray() {
        AuditSerializationSupport support = new AuditSerializationSupport(new ObjectMapper());

        String value = support.serializeMethodArguments(null);

        assertEquals("[]", value);
    }

    @Test
    void serializeArgumentsShouldHandleEmptyArray() {
        AuditSerializationSupport support = new AuditSerializationSupport(new ObjectMapper());

        String value = support.serializeMethodArguments(new Object[0]);

        assertEquals("[]", value);
    }

    @Test
    void serializeArgumentsShouldSerializeNonNullArray() {
        AuditSerializationSupport support = new AuditSerializationSupport(new ObjectMapper());

        String value = support.serializeMethodArguments(new Object[]{"id", 10});

        assertEquals("[\"id\",10]", value);
    }

    @Test
    void serializeValueShouldReturnFallbackWhenSerializerFails() {
        ObjectMapper objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addSerializer(BadPayload.class, new JsonSerializer<BadPayload>() {
            @Override
            public void serialize(BadPayload value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                throw new JsonProcessingException("forced serialization failure") {
                };
            }
        });
        objectMapper.registerModule(module);

        AuditSerializationSupport support = new AuditSerializationSupport(objectMapper);

        String serialized = support.serializeValue(new BadPayload("demo"));

        assertTrue(serialized.startsWith(AuditConstants.SERIALIZATION_FALLBACK_PREFIX));
        assertTrue(serialized.contains("BadPayload"));
    }

    private record BadPayload(String value) {
    }
}
