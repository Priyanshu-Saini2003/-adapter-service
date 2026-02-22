package com.in2it.cats.adapter.v2.creational.config;

import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.entity.Indices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SinkElasticConfigTest {

    private ScdfParsePropertiesDTO scdfParsePropertiesDTO;
    private NodeConfigurationDataEntity nodeConfigurationDataEntity;
    private SinkElasticConfig sinkElasticConfig;

    @BeforeEach
    void setUp() throws Exception {
        scdfParsePropertiesDTO = new ScdfParsePropertiesDTO();
        scdfParsePropertiesDTO.setApplicationProperties(new java.util.HashMap<>());
        scdfParsePropertiesDTO.setPreviousTopicName("prev-topic");

        nodeConfigurationDataEntity = new NodeConfigurationDataEntity();
        WarehouseIndexSetEntity warehouseIndexSet = new WarehouseIndexSetEntity();
        Indices index1 = new Indices();
        index1.setAlias("alias1");
        Indices index2 = new Indices();
        index2.setAlias("alias2");
        warehouseIndexSet.setIndicesList(List.of(index1, index2));
        nodeConfigurationDataEntity.setWarehouseIndexSetEntity(warehouseIndexSet);

        sinkElasticConfig = new SinkElasticConfig(scdfParsePropertiesDTO, nodeConfigurationDataEntity);

        Field kafkaField = SinkElasticConfig.class.getDeclaredField("scdfKafkaIP");
        kafkaField.setAccessible(true);
        kafkaField.set(sinkElasticConfig, "localhost:9092");

        Field clusterNodesField = SinkElasticConfig.class.getDeclaredField("clusterNodes");
        clusterNodesField.setAccessible(true);
        clusterNodesField.set(sinkElasticConfig, "nodes");

        Field clusterNameField = SinkElasticConfig.class.getDeclaredField("clusterName");
        clusterNameField.setAccessible(true);
        clusterNameField.set(sinkElasticConfig, "cluster");

        Field usernameField = SinkElasticConfig.class.getDeclaredField("clusterUserName");
        usernameField.setAccessible(true);
        usernameField.set(sinkElasticConfig, "user");

        Field passwordField = SinkElasticConfig.class.getDeclaredField("clusterUserPassword");
        passwordField.setAccessible(true);
        passwordField.set(sinkElasticConfig, "pass");
    }

    @Test
    void setProperties_shouldPopulateAllProperties() {
        sinkElasticConfig.setProperties();

        Map<String, Object> props = scdfParsePropertiesDTO.getApplicationProperties();

        assertEquals("nodes", props.get("spring.data.elasticsearch.cluster-nodes"));
        assertEquals("cluster", props.get("spring.data.elasticsearch.cluster-name"));
        assertEquals("user", props.get("spring.elasticsearch.username"));
        assertEquals("pass", props.get("spring.elasticsearch.password"));
        assertEquals("localhost:9092", props.get("spring.cloud.stream.kafka.binder.brokers"));
        assertNotNull(props.get("spring.cloud.stream.bindings.messageSaved-in-0.group"));
        assertEquals("alias1,alias2", props.get("elastic.destination.indexname"));
        assertEquals("prev-topic", props.get("spring.cloud.stream.bindings.messageSaved-in-0.destination"));
        assertEquals(false, props.get("elastic.destination.isgenerate_logid"));
        assertEquals(true, props.get("elastic.destination.ismulti.warehouse"));

        assertEquals("alias1,alias2", scdfParsePropertiesDTO.getWarehouseIndexName());
    }

    @Test
    void getSCDFServiceData_shouldReturnNull() {
        assertNull(sinkElasticConfig.getSCDFServiceData());
    }
}
