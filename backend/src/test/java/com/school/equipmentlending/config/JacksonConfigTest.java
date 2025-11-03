package com.school.equipmentlending.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JacksonConfigTest {

    static class Dto { public LocalDateTime when = LocalDateTime.now(); }

    @Test
    void objectMapper_hasJavaTimeModule() throws JsonProcessingException {
        JacksonConfig config = new JacksonConfig();
        ObjectMapper mapper = config.objectMapper();
        String json = mapper.writeValueAsString(new Dto());
        assertTrue(json.contains("when"));
        assertDoesNotThrow(() -> mapper.readValue(json, Dto.class));
    }
}
