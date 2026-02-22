package com.in2it.cats.adapter.v2.creational;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.entity.*;
import com.in2it.cats.adapter.enums.NodeTypeEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.v2.entity.*;

@ExtendWith(MockitoExtension.class)
public class NodeConfigurationBuilderTest {

    @Mock
    private NodeConfigurationRepository nodeConfigurationRepo;

    @Mock
    private NodeFactory nodeFactory;

    @InjectMocks
    private NodeConfigurationBuilder builder;

    @Test
    void cloneNodeConfig_shouldThrowIfNodeIdExists() {
        Map<String, Object> nodeDetails = new HashMap<>();
        nodeDetails.put(Constants.NODE_IDS, "node1");

        when(nodeConfigurationRepo.findByNodeId("node1"))
                .thenReturn(Optional.of(new NodeConfigurationDataEntity()));

        assertThrows(CatsCustomException.class, () -> builder.cloneNodeConfig(nodeDetails, List.of()));
    }

    @Test
    void updateNodeConfig_shouldUpdateWhenNodeExists() {
        Map<String, Object> nodesData = new HashMap<>();
        nodesData.put(Constants.NODE_IDS, "node1");
        nodesData.put("type", "All Source");

        NodeConfigurationDataEntity existingNode = new NodeConfigurationDataEntity();
        existingNode.setNodeId("node1");

        when(nodeConfigurationRepo.findByNodeId("node1")).thenReturn(Optional.of(existingNode));

        SourceConnectionEntity updatedNode = new SourceConnectionEntity();
        updatedNode.setId("SampleID");

        when(nodeFactory.updateNode(existingNode, "indexName", "conn1", "pipe1", "All Source"))
                .thenReturn(updatedNode);

        try (MockedStatic<PipelineUtil> mocked = Mockito.mockStatic(PipelineUtil.class)) {
            mocked.when(() -> PipelineUtil.getIndexName(nodesData)).thenReturn("indexName");

            NodeConfigurationDataEntity result = builder.updateNodeConfig(nodesData, "conn1", "pipe1");

            assertNotNull(result);
            assertEquals("indexName", result.getSampleIndexName());
            assertEquals("pipe1", result.getPipelineId());
            assertEquals(updatedNode, result.getSourceConnectionEntity());
            verify(nodeConfigurationRepo).save(existingNode);
        }
    }

    @Test
    void updateNodeConfig_shouldReturnNullIfNodeNotExists() {
        Map<String, Object> nodesData = new HashMap<>();
        nodesData.put(Constants.NODE_IDS, "nodeX");
        nodesData.put("type", "ALL_SOURCE");

        when(nodeConfigurationRepo.findByNodeId("nodeX")).thenReturn(Optional.empty());

        NodeConfigurationDataEntity result = builder.updateNodeConfig(nodesData, "conn1", "pipe1");
        assertNull(result);
    }

    @Test
    void createNodeConfig_shouldCreateNodeWhenNotExist() {
        Map<String, Object> nodesData = new HashMap<>();
        nodesData.put(Constants.NODE_IDS, "node5");
        nodesData.put("type", "ALL_SOURCE");
        nodesData.put("id", "node5");

        when(nodeConfigurationRepo.findByNodeId("node5")).thenReturn(Optional.empty());

        SourceConnectionEntity newNode = new SourceConnectionEntity();
        when(nodeFactory.createNode("index1", "conn1", "pipe1", "ALL_SOURCE")).thenReturn(newNode);
        try (MockedStatic<PipelineUtil> utilities = mockStatic(PipelineUtil.class)) {
            utilities.when(() -> PipelineUtil.getIndexName(nodesData)).thenReturn("index1");

            NodeConfigurationDataEntity result = builder.createNodeConfig(nodesData, "conn1", "pipe1");

            assertNotNull(result);
            assertEquals(newNode, result.getSourceConnectionEntity());
            assertEquals("index1", result.getSampleIndexName());
            verify(nodeConfigurationRepo).save(result);
        }
    }

    @Test
    void createNodeConfig_shouldReturnNodeWhenExists() {
        Map<String, Object> nodesData = new HashMap<>();
        nodesData.put(Constants.NODE_IDS, "node6");
        nodesData.put("type", "ALL_SOURCE");

        NodeConfigurationDataEntity existingNode = new NodeConfigurationDataEntity();
        when(nodeConfigurationRepo.findByNodeId("node6")).thenReturn(Optional.of(existingNode));

        NodeConfigurationDataEntity result = builder.createNodeConfig(nodesData, "conn1", "pipe1");
        assertNotNull(result);
        assertEquals(existingNode, result);
    }
    
    @Test
    void cloneNodeConfig_shouldCloneAllNodeTypes() {
        for (NodeTypeEnum typeEnum : NodeTypeEnum.values()) {
            Map<String, Object> nodeDetails = new HashMap<>();
            nodeDetails.put(Constants.NODE_IDS, "node2-" + typeEnum.getValue());
            nodeDetails.put(Constants.OLD_NODE_ID, "oldNode-" + typeEnum.getValue());
            nodeDetails.put(Constants.TYPE, typeEnum.getValue());

            NodeConfigurationDataEntity oldNode = new NodeConfigurationDataEntity();
            when(nodeConfigurationRepo.findByNodeId(nodeDetails.get(Constants.NODE_IDS).toString()))
                    .thenReturn(Optional.empty());
            when(nodeConfigurationRepo.findByNodeId(nodeDetails.get(Constants.OLD_NODE_ID).toString()))
                    .thenReturn(Optional.of(oldNode));

            Node mockNode = createMockNodeForType(typeEnum);
            when(nodeFactory.cloneNode(oldNode, typeEnum.getValue())).thenReturn(mockNode);

            when(nodeConfigurationRepo.save(any(NodeConfigurationDataEntity.class)))
                    .thenAnswer(i -> i.getArguments()[0]);

            NodeConfigurationDataEntity result = builder.cloneNodeConfig(nodeDetails, List.of());

            assertNotNull(result);
            switch (typeEnum) {
                case ALL_SOURCE:
                    assertNotNull(result.getSourceConnectionEntity());
                    break;
                case PROCESSOR:
                    assertNotNull(result.getParsingEntity());
                    break;
                case NORMALIZATION:
                    assertNotNull(result.getNormalizationEntity());
                    break;
                case CLASSICFICATION:
                    assertNotNull(result.getClassificationV2Entity());
                    break;
                case WAREHOUSE:
                    assertNotNull(result.getWarehouseIndexSetEntity());
                    break;
                case DATA_MAPPER:
                    assertNotNull(result.getDataMapperEntity());
                    break;
            }
        }
    }

    private Node createMockNodeForType(NodeTypeEnum typeEnum) {
        switch (typeEnum) {
            case ALL_SOURCE:
                return new SourceConnectionEntity();
            case PROCESSOR:
                return new ParsingEntity();
            case NORMALIZATION:
                return new NormalizationEntity();
            case CLASSICFICATION:
                return new ClassificationV2Entity();
            case WAREHOUSE:
                return new WarehouseIndexSetEntity();
            case DATA_MAPPER:
                return new DataMapperEntity();
            default:
                throw new IllegalArgumentException("Unknown type: " + typeEnum);
        }
    }

    @Test
    void cloneNodeConfig_shouldThrowException_whenNodeAlreadyExists() {
        Map<String, Object> nodeDetails = new HashMap<>();
        nodeDetails.put(Constants.NODE_IDS, "node2");
        nodeDetails.put(Constants.OLD_NODE_ID, "oldNode");
        nodeDetails.put(Constants.TYPE, NodeTypeEnum.PROCESSOR.getValue());

        NodeConfigurationDataEntity existingNode = new NodeConfigurationDataEntity();
        when(nodeConfigurationRepo.findByNodeId("node2")).thenReturn(Optional.of(existingNode));

        CatsCustomException exception = assertThrows(CatsCustomException.class,
                () -> builder.cloneNodeConfig(nodeDetails, List.of()));

        assertEquals("node.allready.exist", exception.getErrorMsg());
        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
    }

    @Test
    void cloneNodeConfig_shouldThrowException_whenOldNodeNotFound() {
        Map<String, Object> nodeDetails = new HashMap<>();
        nodeDetails.put(Constants.NODE_IDS, "node2");
        nodeDetails.put(Constants.OLD_NODE_ID, "oldNode");
        nodeDetails.put(Constants.TYPE, NodeTypeEnum.PROCESSOR.getValue());

        when(nodeConfigurationRepo.findByNodeId("node2")).thenReturn(Optional.empty());
        when(nodeConfigurationRepo.findByNodeId("oldNode")).thenReturn(Optional.empty());

        CatsCustomException exception = assertThrows(CatsCustomException.class,
                () -> builder.cloneNodeConfig(nodeDetails, List.of()));

        assertEquals("data.does.not.exist", exception.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
    }
}
