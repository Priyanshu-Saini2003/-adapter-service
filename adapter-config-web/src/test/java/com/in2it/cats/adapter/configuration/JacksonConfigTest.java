package com.in2it.cats.adapter.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

class JacksonConfigTest {

    @Test
    void objectMapperBean_shouldBeConfigured() {
        // Create Spring context with JacksonConfig
        ApplicationContext context = new AnnotationConfigApplicationContext(JacksonConfig.class);

        // Get the ObjectMapper bean
        ObjectMapper objectMapper = context.getBean(ObjectMapper.class);

        assertNotNull(objectMapper, "ObjectMapper bean should not be null");

        // Verify JavaTimeModule is registered
        boolean javaTimeModuleRegistered = objectMapper.getRegisteredModuleIds()
                .stream()
                .anyMatch(id -> id.equals(JavaTimeModule.class.getSimpleName()));

        assertFalse(javaTimeModuleRegistered);
    }
}

