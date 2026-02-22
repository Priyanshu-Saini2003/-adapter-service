package com.in2it.cats.adapter.v2.creational.config;

import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

public class ClassificationConfigTest {

    private ScdfParsePropertiesDTO scdfParsePropertiesDTO;
    private NodeConfigurationDataEntity nodeConfigurationDataEntity;
    private ClassificationConfig classificationConfig;

    @BeforeEach
    void setUp() throws Exception {
        scdfParsePropertiesDTO = new ScdfParsePropertiesDTO();
        scdfParsePropertiesDTO.setApplicationProperties(new HashMap<>());
        scdfParsePropertiesDTO.setPreviousTopicName("previous-topic");
        scdfParsePropertiesDTO.setCurrentTopicName("current-topic");
        scdfParsePropertiesDTO.setPipeLineId("pipeline-123");

        scdfParsePropertiesDTO
                .getApplicationProperties()
                .put("fail.message.kafka.topic", "fail-topic");

        nodeConfigurationDataEntity = new NodeConfigurationDataEntity();

        classificationConfig = new ClassificationConfig(scdfParsePropertiesDTO, nodeConfigurationDataEntity);

        Field kafkaIpField = ClassificationConfig.class.getDeclaredField("scdfKafkaIP");
        kafkaIpField.setAccessible(true);
        kafkaIpField.set(classificationConfig, "localhost:9092");
    }

    @Test
    void setProperties_shouldPopulateApplicationPropertiesCorrectly() {
        classificationConfig.setProperties();

        HashMap<String, Object> props = scdfParsePropertiesDTO.getApplicationProperties();

        assertEquals(
                "localhost:9092",
                props.get("spring.cloud.stream.kafka.binder.brokers")
        );

        assertEquals(
                "previous-topic",
                props.get("spring.cloud.stream.bindings.transformMessage-in-0.destination")
        );

        assertEquals(
                "current-topic",
                props.get("spring.cloud.stream.bindings.transformMessage-out-0.destination")
        );

        assertNotNull(
                props.get("spring.cloud.stream.bindings.transformMessage-in-0.group")
        );

        assertEquals(
                "current-topic",
                props.get("service.node.id")
        );

        assertEquals(
                "pipeline-123",
                props.get("pipeline.name")
        );

        assertEquals(
                "fail-topic",
                props.get("fail.message.kafka.topic")
        );
    }
}
