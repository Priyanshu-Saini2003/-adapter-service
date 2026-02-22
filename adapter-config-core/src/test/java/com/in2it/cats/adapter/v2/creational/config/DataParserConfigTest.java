package com.in2it.cats.adapter.v2.creational.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.ParserTypeMasterDataRepository;
import com.in2it.cats.adapter.repo.v2.ParsingRepository;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DataParserConfigTest {

    private ScdfParsePropertiesDTO scdfParsePropertiesDTO;
    private NodeConfigurationDataEntity nodeConfigurationDataEntity;
    private DataParserConfig dataParserConfig;

    private ParserTypeMasterDataRepository parserTypeMasterDataRepository;
    private ParsingRepository parsingRepository;

    @BeforeEach
    void setUp() throws Exception {
        scdfParsePropertiesDTO = new ScdfParsePropertiesDTO();
        scdfParsePropertiesDTO.setApplicationProperties(new HashMap<>());
        scdfParsePropertiesDTO.setPreviousTopicName("prev-topic");
        scdfParsePropertiesDTO.setCurrentTopicName("curr-topic");
        scdfParsePropertiesDTO.setPipeLineId("pipeline-1");
        scdfParsePropertiesDTO.getApplicationProperties().put("fail.message.kafka.topic", "fail-topic");

        nodeConfigurationDataEntity = new NodeConfigurationDataEntity();
        nodeConfigurationDataEntity.setNodeId("node-1");
        nodeConfigurationDataEntity.setPipelineId("pipeline-1");

        parserTypeMasterDataRepository = mock(ParserTypeMasterDataRepository.class);
        parsingRepository = mock(ParsingRepository.class);

        dataParserConfig = new DataParserConfig(scdfParsePropertiesDTO, nodeConfigurationDataEntity);

        var parserRepoField = DataParserConfig.class.getDeclaredField("parserTypeMasterDataRepository");
        parserRepoField.setAccessible(true);
        parserRepoField.set(dataParserConfig, parserTypeMasterDataRepository);

        var parsingRepoField = DataParserConfig.class.getDeclaredField("parsingRepository");
        parsingRepoField.setAccessible(true);
        parsingRepoField.set(dataParserConfig, parsingRepository);

        var kafkaField = DataParserConfig.class.getDeclaredField("scdfKafkaIP");
        kafkaField.setAccessible(true);
        kafkaField.set(dataParserConfig, "localhost:9092");
    }

    @Test
    void setProperties_shouldPopulateAllDataParserConfiguration() throws Exception {
        ParsingEntity parsingEntity = new ParsingEntity();
        parsingEntity.setId("parse-1");

        when(parsingRepository.findByNodeIdAndPipelineId("node-1", "pipeline-1"))
                .thenReturn(Optional.of(parsingEntity));

        dataParserConfig.setProperties();

        Map<String, Object> props = scdfParsePropertiesDTO.getApplicationProperties();
        assertEquals("localhost:9092", props.get("spring.cloud.stream.kafka.binder.brokers"));
        assertEquals("prev-topic", props.get("spring.cloud.stream.bindings.transformMessage-in-0.destination"));
        assertEquals("curr-topic", props.get("spring.cloud.stream.bindings.transformMessage-out-0.destination"));
        assertNotNull(props.get("spring.cloud.stream.bindings.transformMessage-in-0.group"));
        assertEquals("curr-topic", props.get("service.node.id"));
        assertEquals("pipeline-1", props.get("pipeline.name"));
        assertEquals("fail-topic", props.get("fail.message.kafka.topic"));

        Object processorGroks = props.get("processor.groks");
        assertNotNull(processorGroks);

        String expectedBase64 = Base64.getEncoder().encodeToString(
                new ObjectMapper().writeValueAsString(parsingEntity)
                        .getBytes(StandardCharsets.UTF_8)
        );
        assertEquals(expectedBase64, processorGroks);
    }

    @Test
    void getSCDFServiceData_shouldThrowCatsCustomException_whenParsingNotFound() {
        when(parsingRepository.findByNodeIdAndPipelineId("node-1", "pipeline-1"))
                .thenReturn(Optional.empty());

        CatsCustomException ex = assertThrows(CatsCustomException.class,
                () -> dataParserConfig.getSCDFServiceData());

        assertTrue(ex.getMessage().contains("Bucket doesn't exist"));
        assertEquals("data.does.not.exist", ex.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    }

    @Test
    void getSCDFServiceData_shouldThrowRuntimeException_whenJsonProcessingFails() {
        ParsingEntity parsingEntity = new ParsingEntity();
        parsingEntity.setId("parse-1");

        when(parsingRepository.findByNodeIdAndPipelineId("node-1", "pipeline-1"))
                .thenReturn(Optional.of(parsingEntity));

        try (MockedConstruction<ObjectMapper> mocked = Mockito.mockConstruction(ObjectMapper.class,
                (mock, context) -> {
                    when(mock.writeValueAsString(any()))
                            .thenThrow(new JsonProcessingException("fail") {});
                })) {

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> dataParserConfig.getSCDFServiceData());

            assertTrue(ex.getMessage().contains(
                    "Failed to serialize updated parsing grok Object for core service properties input data"
            ));
        }
    }
}
