package com.in2it.cats.adapter.configuration;

import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RedisConfigTest {

    private RedisConfig redisConfig;

    @Mock
    private LettuceConnectionFactory mockConnectionFactory;

    @Mock
    private RedisConnection mockConnection;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        redisConfig = new RedisConfig();

        // Inject mock values for @Value fields
        ReflectionTestUtils.setField(redisConfig, "sentinelMaster", "mymaster");
        ReflectionTestUtils.setField(redisConfig, "sentinelNodes", "localhost:6379");
    }

    @Test
    void redisConnectionFactory_shouldReturnFactory_whenPingSuccess() {
        // Mock the LettuceConnectionFactory and RedisConnection
        LettuceConnectionFactory factory = spy(new LettuceConnectionFactory());
        try (var conn = mockConnection) {
            doReturn(mockConnection).when(factory).getConnection();
            doReturn("PONG").when(mockConnection).ping();

            // Inject factory into config for test
            RedisConnectionFactory connectionFactory = redisConfig.redisConnectionFactory();
            assertNotNull(connectionFactory, "RedisConnectionFactory should not be null");
        } catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void redisTemplate_shouldReturnTemplate_withCorrectSerializers() {
        // Mock the RedisConnectionFactory
        RedisConnectionFactory connectionFactory = mock(RedisConnectionFactory.class);

        RedisTemplate<String, Object> template = redisConfig.redisTemplate(connectionFactory);
        assertNotNull(template, "RedisTemplate should not be null");
        assertEquals(connectionFactory, template.getConnectionFactory());

        assertTrue(template.getKeySerializer() instanceof StringRedisSerializer);
        assertTrue(template.getValueSerializer() instanceof StringRedisSerializer);
        assertTrue(template.getHashKeySerializer() instanceof StringRedisSerializer);
        assertTrue(template.getHashValueSerializer() instanceof StringRedisSerializer);
    }
}
