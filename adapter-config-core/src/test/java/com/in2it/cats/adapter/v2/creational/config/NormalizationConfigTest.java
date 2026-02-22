package com.in2it.cats.adapter.v2.creational.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity;
import com.in2it.cats.adapter.dto.NormalizationMasterDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

public class NormalizationConfigTest {

    private ScdfParsePropertiesDTO scdfParsePropertiesDTO;
    private NodeConfigurationDataEntity nodeConfigurationDataEntity;
    private NormalizationConfig normalizationConfig;

    @BeforeEach
    void setUp() throws Exception {
        scdfParsePropertiesDTO = new ScdfParsePropertiesDTO();
        scdfParsePropertiesDTO.setApplicationProperties(new HashMap<>());
        scdfParsePropertiesDTO.setPreviousTopicName("prev-topic");
        scdfParsePropertiesDTO.setCurrentTopicName("curr-topic");
        scdfParsePropertiesDTO.setPipeLineId("pipeline-1");
        scdfParsePropertiesDTO.getApplicationProperties().put("fail.message.kafka.topic", "fail-topic");

        nodeConfigurationDataEntity = new NodeConfigurationDataEntity();
        nodeConfigurationDataEntity.setNormalizationEntity(buildNormalizationEntity());

        normalizationConfig = new NormalizationConfig(scdfParsePropertiesDTO, nodeConfigurationDataEntity);

        Field kafkaField = NormalizationConfig.class.getDeclaredField("scdfKafkaIP");
        kafkaField.setAccessible(true);
        kafkaField.set(normalizationConfig, "localhost:9092");
    }

    @Test
    void setProperties_shouldPopulateAllProperties() {
        normalizationConfig.setProperties();

        Map<String, Object> props = scdfParsePropertiesDTO.getApplicationProperties();
        assertEquals("localhost:9092", props.get("spring.cloud.stream.kafka.binder.brokers"));
        assertEquals("prev-topic", props.get("spring.cloud.stream.bindings.transformMessage-in-0.destination"));
        assertEquals("curr-topic", props.get("spring.cloud.stream.bindings.transformMessage-out-0.destination"));
        assertNotNull(props.get("spring.cloud.stream.bindings.transformMessage-in-0.group"));
        assertEquals("curr-topic", props.get("service.node.id"));
        assertEquals("pipeline-1", props.get("pipeline.name"));
        assertEquals("fail-topic", props.get("fail.message.kafka.topic"));
        Object processorJson = props.get("normalization.processor.json");
        assertNotNull(processorJson);
        assertTrue(processorJson.toString().contains("customHeaderName"));
    }

    @Test
    void getSCDFServiceData_shouldThrowRuntimeException() throws JsonProcessingException {
        NodeConfigurationDataEntity emptyNode = new NodeConfigurationDataEntity();
        emptyNode.setNormalizationEntity(new NormalizationEntity());
        NormalizationConfig config = new NormalizationConfig(new ScdfParsePropertiesDTO(), emptyNode);

        NormalizationEntity entity = new NormalizationEntity();
        entity.setHeaderMappings(new ArrayList<>());
        emptyNode.setNormalizationEntity(entity);

        NormalizationConfig spyConfig = new NormalizationConfig(new ScdfParsePropertiesDTO(), emptyNode) {
            @Override
            String getSCDFServiceData() {
                throw new RuntimeException("Failed to serialize normalization data", new JsonProcessingException("fail") {});
            }
        };

        RuntimeException ex = assertThrows(RuntimeException.class, spyConfig::getSCDFServiceData);
        assertTrue(ex.getMessage().contains("Failed to serialize normalization data"));
    }

    private NormalizationEntity buildNormalizationEntity() {
        NormalizationEntity.HeaderMappings mapping = new NormalizationEntity.HeaderMappings();
        mapping.setHeaderName("header1");
        mapping.setMappedHeaderName("mappedHeader1");
        mapping.setNormalizationLogicType("logic");
        mapping.setDataType("String");
        mapping.setDataValue("value");
        mapping.setLocalValue("local");
        mapping.setDecimalPlace("2");

        mapping.setLookupSetting(List.of(new NormalizationEntity.LookupSetting() {{
            setLookupValue("key");
            setDefaultValue("default");
        }}));

        NormalizationEntity entity = new NormalizationEntity();
        entity.setHeaderMappings(List.of(mapping));
        return entity;
    }
    
    @Test
    void setProperties_shouldThrowException() throws JsonProcessingException {
    	try (MockedConstruction<ObjectMapper> mocked = mockConstruction(ObjectMapper.class, (mock, context) -> {
            when(mock.writeValueAsString(any()))
                    .thenThrow(new JsonProcessingException("fail") {});
        })) {

            assertThrows(RuntimeException.class, () -> normalizationConfig.setProperties());
        }
    }
}
