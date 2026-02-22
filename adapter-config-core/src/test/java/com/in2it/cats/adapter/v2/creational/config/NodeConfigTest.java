package com.in2it.cats.adapter.v2.creational.config;

import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NodeConfigTest {

    private ScdfParsePropertiesDTO scdfParsePropertiesDTO;
    private NodeConfigurationDataEntity nodeConfigurationDataEntity;
    private NodeConfig nodeConfig;

    @BeforeEach
    void setUp() {
        scdfParsePropertiesDTO = new ScdfParsePropertiesDTO();
        nodeConfigurationDataEntity = new NodeConfigurationDataEntity();
        nodeConfig = new NodeConfig(scdfParsePropertiesDTO, nodeConfigurationDataEntity) {
            @Override
            void setProperties() {
            }
        };
    }

    @Test
    void constructor_shouldInitializeFields() {
        assertEquals(scdfParsePropertiesDTO, nodeConfig.scdfParsePropertiesDTO);
        assertEquals(nodeConfigurationDataEntity, nodeConfig.nodeConfigurationDataEntity);
    }

    @Test
    void setProperties_shouldDoNothing() {
        nodeConfig.setProperties();
        assertNotNull(nodeConfig);
    }
}
