package com.in2it.cats.adapter.configuration;

import com.in2it.cats.adapter.serviceImpl.AdpterServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {
    public static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(RedisConfig.class);
    @Value("${spring.redis.sentinel.master}")
    private String sentinelMaster;

    @Value("${spring.redis.sentinel.nodes}")
    private String sentinelNodes;


    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration standaloneConfig = new RedisStandaloneConfiguration();
        logger.info("value being passed from property {}" , sentinelNodes);

        String[] nodeParts = sentinelNodes.split(":");
        standaloneConfig.setHostName(nodeParts[0]);
        standaloneConfig.setPort(Integer.parseInt(nodeParts[1]));

        LettuceConnectionFactory connectionFactory = new LettuceConnectionFactory(standaloneConfig);
        connectionFactory.afterPropertiesSet(); // initialize factory

        try (var connection = connectionFactory.getConnection()) {
            String pingResponse = connection.ping();
            if ("PONG".equalsIgnoreCase(pingResponse)) {
               logger.info("Redis connection successful! PING returned:{}", pingResponse);
            } else {
                logger.error("Redis connection test failed. PING returned: {}" , pingResponse);
            }
        } catch (Exception e) {
            logger.error("Redis connection failed: {}" , e.getMessage());
            e.printStackTrace();
        }

        return connectionFactory;
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        template.setKeySerializer(new StringRedisSerializer());

        template.setHashKeySerializer(new StringRedisSerializer());

        template.setHashValueSerializer(new StringRedisSerializer());

        template.setValueSerializer(new StringRedisSerializer());

        template.afterPropertiesSet();
        return template;
    }


}
