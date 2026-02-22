package com.in2it.cats.adapter.v2.creational.config;

import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class JsonProcessorConfigTest {

    private ScdfParsePropertiesDTO scdfParsePropertiesDTO;
    private NodeConfigurationDataEntity nodeConfigurationDataEntity;
    private JsonProcessorConfig jsonProcessorConfig;

    @BeforeEach
    void setUp() {
        scdfParsePropertiesDTO = new ScdfParsePropertiesDTO();
        nodeConfigurationDataEntity = new NodeConfigurationDataEntity();
        jsonProcessorConfig = new JsonProcessorConfig(scdfParsePropertiesDTO, nodeConfigurationDataEntity);
    }

    @Test
    void setProperties_shouldDoNothing() {
        jsonProcessorConfig.setProperties();
        assertNotNull(jsonProcessorConfig);
    }

    @Test
    void getSCDFServiceData_shouldReturnNull() {
        assertNull(jsonProcessorConfig.getSCDFServiceData());
    }
}
