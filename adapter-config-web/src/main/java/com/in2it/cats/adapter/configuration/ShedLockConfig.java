package com.in2it.cats.adapter.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mongodb.client.MongoClient;

import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.mongo.MongoLockProvider;

@Slf4j
@Configuration
public class ShedLockConfig {

    @Value("${spring.data.mongodb.database}")
    private String database;
    @Bean
    public LockProvider lockProvider(MongoClient mongoClient) {
        log.debug("initializing been for scheduler");
        return new MongoLockProvider(mongoClient.getDatabase(database));
    }
}
