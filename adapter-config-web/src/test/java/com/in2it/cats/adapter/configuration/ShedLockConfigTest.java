package com.in2it.cats.adapter.configuration;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.mongo.MongoLockProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShedLockConfigTest {

    private ShedLockConfig shedLockConfig;

    @BeforeEach
    void setUp() {
        shedLockConfig = new ShedLockConfig();
        // inject @Value property
        ReflectionTestUtils.setField(shedLockConfig, "database", "myDatabase");
    }

    @Test
    void lockProvider_shouldReturnMongoLockProvider() {
        // Mock MongoClient and MongoDatabase
        MongoClient mongoClient = mock(MongoClient.class);
        MongoDatabase mongoDatabase = mock(MongoDatabase.class);
        when(mongoClient.getDatabase("myDatabase")).thenReturn(mongoDatabase);

        LockProvider lockProvider = shedLockConfig.lockProvider(mongoClient);

        assertNotNull(lockProvider, "LockProvider should not be null");
        assertTrue(lockProvider instanceof MongoLockProvider, "Should be an instance of MongoLockProvider");

        // verify mongoClient.getDatabase called with correct database name
        verify(mongoClient).getDatabase("myDatabase");
    }
}

