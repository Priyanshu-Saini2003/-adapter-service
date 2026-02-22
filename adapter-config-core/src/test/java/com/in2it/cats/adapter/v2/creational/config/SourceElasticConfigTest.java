package com.in2it.cats.adapter.v2.creational.config;

import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.SourceConnectionEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SourceElasticConfigTest {

    private ScdfParsePropertiesDTO scdfParsePropertiesDTO;
    private NodeConfigurationDataEntity nodeConfigurationDataEntity;
    private SourceElasticConfig sourceElasticConfig;

    @BeforeEach
    void setUp() throws Exception {
        scdfParsePropertiesDTO = new ScdfParsePropertiesDTO();
        scdfParsePropertiesDTO.setApplicationProperties(new java.util.HashMap<>());
        scdfParsePropertiesDTO.setPauseTimeInMillis(1000L);
        scdfParsePropertiesDTO.setCurrentTopicName("curr-topic");
        scdfParsePropertiesDTO.setPipelineVersion("v1");

        SourceConnectionEntity sourceConnection = new SourceConnectionEntity();
        sourceConnection.setIndexName("source-index");

        nodeConfigurationDataEntity = new NodeConfigurationDataEntity();
        nodeConfigurationDataEntity.setSourceConnectionEntity(sourceConnection);

        sourceElasticConfig = new SourceElasticConfig(scdfParsePropertiesDTO, nodeConfigurationDataEntity);

        Field kafkaField = SourceElasticConfig.class.getDeclaredField("scdfKafkaIP");
        kafkaField.setAccessible(true);
        kafkaField.set(sourceElasticConfig, "localhost:9092");

        Field clusterNodesField = SourceElasticConfig.class.getDeclaredField("clusterNodes");
        clusterNodesField.setAccessible(true);
        clusterNodesField.set(sourceElasticConfig, "nodes");

        Field clusterNameField = SourceElasticConfig.class.getDeclaredField("clusterName");
        clusterNameField.setAccessible(true);
        clusterNameField.set(sourceElasticConfig, "cluster");

        Field usernameField = SourceElasticConfig.class.getDeclaredField("clusterUserName");
        usernameField.setAccessible(true);
        usernameField.set(sourceElasticConfig, "user");

        Field passwordField = SourceElasticConfig.class.getDeclaredField("clusterUserPassword");
        passwordField.setAccessible(true);
        passwordField.set(sourceElasticConfig, "pass");
    }

    @Test
    void setProperties_shouldPopulateAllProperties() {
        sourceElasticConfig.setProperties();

        Map<String, Object> props = scdfParsePropertiesDTO.getApplicationProperties();

        assertEquals("nodes", props.get("spring.data.elasticsearch.cluster-nodes"));
        assertEquals("cluster", props.get("spring.data.elasticsearch.cluster-name"));
        assertEquals("user", props.get("spring.elasticsearch.username"));
        assertEquals("pass", props.get("spring.elasticsearch.password"));
        assertEquals("localhost:9092", props.get("spring.cloud.stream.kafka.binder.brokers"));
        assertEquals("source-index", scdfParsePropertiesDTO.getIndexName());
        assertEquals("source-index", props.get("elastic.destination.indexname"));
        assertEquals(1000L, props.get("elastic.destination.startTimestamp"));
        assertEquals("curr-topic", props.get("spring.cloud.stream.bindings.addMessageToSource-out-0.destination"));
        assertEquals("v1", props.get("pipeline.version.name"));
    }

    @Test
    void getSCDFServiceData_shouldReturnNull() {
        assertNull(sourceElasticConfig.getSCDFServiceData());
    }
}
