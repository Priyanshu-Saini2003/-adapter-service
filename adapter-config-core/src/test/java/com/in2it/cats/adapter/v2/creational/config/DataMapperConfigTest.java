package com.in2it.cats.adapter.v2.creational.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.*;
import com.in2it.cats.adapter.master.entity.SchemaDetailsMaster;
import com.in2it.cats.adapter.repo.SchemaDetailsMasterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataMapperConfigTest {

    @Mock
    private SchemaDetailsMasterRepository schemaDetailsMasterRepository;

    private ScdfParsePropertiesDTO scdfParsePropertiesDTO;
    private NodeConfigurationDataEntity nodeConfigurationDataEntity;
    private DataMapperConfig dataMapperConfig;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws Exception {

        scdfParsePropertiesDTO = new ScdfParsePropertiesDTO();
        scdfParsePropertiesDTO.setApplicationProperties(new HashMap<>());
        scdfParsePropertiesDTO.setPreviousTopicName("prev-topic");
        scdfParsePropertiesDTO.setCurrentTopicName("curr-topic");
        scdfParsePropertiesDTO.setPipeLineId("pipeline-1");
        scdfParsePropertiesDTO.getApplicationProperties()
                .put("fail.message.kafka.topic", "fail-topic");

        nodeConfigurationDataEntity = new NodeConfigurationDataEntity();
        nodeConfigurationDataEntity.setDataMapperEntity(buildDataMapperEntity());

        dataMapperConfig = new DataMapperConfig(scdfParsePropertiesDTO, nodeConfigurationDataEntity);

        Field kafkaField = DataMapperConfig.class.getDeclaredField("scdfKafkaIP");
        kafkaField.setAccessible(true);
        kafkaField.set(dataMapperConfig, "localhost:9092");

        Field repoField = DataMapperConfig.class.getDeclaredField("schemaDetailsMasterRepository");
        repoField.setAccessible(true);
        repoField.set(dataMapperConfig, schemaDetailsMasterRepository);

        mockSchemaDetailsMasterRepository();
    }

    @Test
    void setProperties_shouldPopulateAllDataMapperConfiguration() {
        dataMapperConfig.setProperties();

        Map<String, Object> props = scdfParsePropertiesDTO.getApplicationProperties();

        assertEquals("localhost:9092", props.get("spring.cloud.stream.kafka.binder.brokers"));

        assertEquals("prev-topic", props.get("spring.cloud.stream.bindings.transformMessage-in-0.destination"));

        assertEquals("curr-topic", props.get("spring.cloud.stream.bindings.transformMessage-out-0.destination"));

        assertNotNull(props.get("spring.cloud.stream.bindings.transformMessage-in-0.group"));

        assertEquals("curr-topic", props.get("service.node.id"));
        assertEquals("pipeline-1", props.get("pipeline.name"));
        assertEquals("fail-topic", props.get("fail.message.kafka.topic"));

        Object mapperConfig = props.get("isense.processor.mapper.config");
        assertNotNull(mapperConfig);

        String json = mapperConfig.toString();
        assertTrue(json.contains("schemaName"));
        assertTrue(json.contains("ONE_TO_ONE"));
        assertTrue(json.contains("LOOK_UP"));
        assertTrue(json.contains("DERIVED"));
        assertTrue(json.contains("lookUpMapping"));
    }

    private DataMapperEntity buildDataMapperEntity() {
        DataMapperEntity.SourceHeader sourceHeader = new DataMapperEntity.SourceHeader("1", "src_col", "string", null);

        DataMapperEntity.DestinationHeader destinationHeader =
                new DataMapperEntity.DestinationHeader(
                        "1", "dest_col", "string", false, null, null);

        DataMapperEntity.HeaderInfo oneToOne =
                new DataMapperEntity.HeaderInfo(
                        List.of(sourceHeader),
                        List.of(destinationHeader),
                        null
                );

        DataMapperEntity.TransformationOperation operation =
                new DataMapperEntity.TransformationOperation("SPLIT", null, null);

        DataMapperEntity.DataTransformation transformation =
                new DataMapperEntity.DataTransformation("script-1", operation);

        DataMapperEntity.HeaderInfo derived =
                new DataMapperEntity.HeaderInfo(
                        List.of(sourceHeader),
                        List.of(destinationHeader),
                        transformation
                );

        DataMapperEntity.SchemaInfo schemaInfo =
                new DataMapperEntity.SchemaInfo(
                        "test-schema",
                        "desc",
                        false,
                        false,
                        "mapper-1",
                        List.of(oneToOne, derived)
                );

        return new DataMapperEntity(
                "id",
                "pipeline-1",
                "node-1",
                "prev-node",
                List.of(schemaInfo)
        );
    }

    private void mockSchemaDetailsMasterRepository() {

        HeaderMappingList headerMapping =
                new HeaderMappingList(
                        "src_col",
                        "dest_col",
                        "lookup",
                        Map.of("key", Map.of("A", "B")),
                        null,
                        null
                );

        MappingList mappingList =
                new MappingList(
                        "mapper-1",
                        List.of(headerMapping)
                );

        SchemaDetailsMaster master =
                new SchemaDetailsMaster(
                        "1",
                        "test-schema",
                        "desc",
                        "category",
                        List.of(),
                        List.of(mappingList)
                );

        when(schemaDetailsMasterRepository.findBySchemaName("test-schema"))
                .thenReturn(Optional.of(master));
    }
    
    @Test
    void setProperties_shouldThrowException() throws JsonProcessingException {
    	try (MockedConstruction<ObjectMapper> mocked = mockConstruction(ObjectMapper.class, (mock, context) -> {
            when(mock.writeValueAsString(any()))
                    .thenThrow(new JsonProcessingException("fail") {});
        })) {

            assertThrows(RuntimeException.class, () -> dataMapperConfig.setProperties());
        }
    }
    
}
