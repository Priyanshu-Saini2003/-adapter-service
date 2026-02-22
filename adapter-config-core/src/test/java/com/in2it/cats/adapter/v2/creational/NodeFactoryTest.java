package com.in2it.cats.adapter.v2.creational;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.adapter.entity.ClassificationEntity;
import com.in2it.cats.adapter.entity.DataMapperEntity;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity;
import com.in2it.cats.adapter.entity.SourceConnectionEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;
import com.in2it.cats.adapter.v2.entity.Node;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;

@ExtendWith(MockitoExtension.class)
public class NodeFactoryTest {

    @Mock
    private SourceBuilder sourceBuilder;

    @Mock
    private DataParserBuilder dataParserBuilder;

    @Mock
    private NormalizationBuilder normalizationBuilder;

    @Mock
    private ClassificationBuilder classificationBuilder;

    @Mock
    private DataMapperBuilder dataMapperBuilder;

    @Mock
    private DataWarehouseBuilder dataWarehouseBuilder;

    @InjectMocks
    private NodeFactory nodeFactory;

    @Mock
    private NodeConfigurationDataEntity nodeConfig;

    @Mock
    private Node node;

    @Test
    void cloneNode_shouldReturnSourceConnectionEntity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        SourceConnectionEntity source = new SourceConnectionEntity();
        entity.setSourceConnectionEntity(source);

        when(sourceBuilder.cloneSource(source)).thenReturn(source);

        Node result = nodeFactory.cloneNode(entity, "All Source");

        assertNotNull(result);
        verify(sourceBuilder).cloneSource(source);
    }

    @Test
    void cloneNode_shouldReturnParsingEntity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        ParsingEntity parsing = new ParsingEntity();
        entity.setParsingEntity(parsing);

        when(dataParserBuilder.cloneBucket(parsing)).thenReturn(parsing);

        Node result = nodeFactory.cloneNode(entity, "Data Parsing");

        assertNotNull(result);
        verify(dataParserBuilder).cloneBucket(parsing);
    }

    @Test
    void cloneNode_shouldReturnNormalizationEntity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        NormalizationEntity normalization = new NormalizationEntity();
        entity.setNormalizationEntity(normalization);

        when(normalizationBuilder.cloneNormalization(normalization)).thenReturn(normalization);

        Node result = nodeFactory.cloneNode(entity, "Data Normalisation");

        assertNotNull(result);
        verify(normalizationBuilder).cloneNormalization(normalization);
    }

    @Test
    void cloneNode_shouldReturnClassificationV2Entity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        ClassificationV2Entity classification = new ClassificationV2Entity();
        entity.setClassificationV2Entity(classification);

        when(classificationBuilder.cloneClassification(classification)).thenReturn(classification);

        Node result = nodeFactory.cloneNode(entity, "Data Classification");

        assertNotNull(result);
        verify(classificationBuilder).cloneClassification(classification);
    }

    @Test
    void cloneNode_shouldReturnDataMapperEntity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        DataMapperEntity dataMapper = new DataMapperEntity();
        entity.setDataMapperEntity(dataMapper);

        when(dataMapperBuilder.cloneDataMapper(dataMapper)).thenReturn(dataMapper);

        Node result = nodeFactory.cloneNode(entity, "Data Mapper");

        assertNotNull(result);
        verify(dataMapperBuilder).cloneDataMapper(dataMapper);
    }

    @Test
    void cloneNode_shouldReturnWarehouseIndexSetEntity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        WarehouseIndexSetEntity warehouse = new WarehouseIndexSetEntity();
        entity.setWarehouseIndexSetEntity(warehouse);

        when(dataWarehouseBuilder.cloneWarehouse(warehouse)).thenReturn(warehouse);

        Node result = nodeFactory.cloneNode(entity, "Data Warehouse");

        assertNotNull(result);
        verify(dataWarehouseBuilder).cloneWarehouse(warehouse);
    }
    
    @Test
    void createNode_shouldReturnSourceConnectionEntity() {
        SourceConnectionEntity source = new SourceConnectionEntity();
        when(sourceBuilder.createSource("index", "conn", "pipe")).thenReturn(source);

        Node result = nodeFactory.createNode("index", "conn", "pipe", "All Source");

        assertNotNull(result);
        verify(sourceBuilder).createSource("index", "conn", "pipe");
    }

    @Test
    void createNode_shouldReturnParsingEntity() {
        ParsingEntity parsing = new ParsingEntity();
        when(dataParserBuilder.createBucket()).thenReturn(parsing);

        Node result = nodeFactory.createNode("index", "conn", "pipe", "Data Parsing");

        assertNotNull(result);
        verify(dataParserBuilder).createBucket();
    }

    @Test
    void createNode_shouldReturnNormalizationEntity() {
        NormalizationEntity normalization = new NormalizationEntity();
        when(normalizationBuilder.createNormalization()).thenReturn(normalization);

        Node result = nodeFactory.createNode("index", "conn", "pipe", "Data Normalisation");

        assertNotNull(result);
        verify(normalizationBuilder).createNormalization();
    }

    @Test
    void createNode_shouldReturnClassificationV2Entity() {
        ClassificationEntity classification = new ClassificationEntity();
        when(classificationBuilder.createClassification()).thenReturn(classification);

        Node result = nodeFactory.createNode("index", "conn", "pipe", "Data Classification");

        assertNotNull(result);
        verify(classificationBuilder).createClassification();
    }

    @Test
    void createNode_shouldReturnDataMapperEntity() {
        DataMapperEntity dataMapper = new DataMapperEntity();
        when(dataMapperBuilder.createDataMapper()).thenReturn(dataMapper);

        Node result = nodeFactory.createNode("index", "conn", "pipe", "Data Mapper");

        assertNotNull(result);
        verify(dataMapperBuilder).createDataMapper();
    }

    @Test
    void createNode_shouldReturnWarehouseIndexSetEntity() {
        WarehouseIndexSetEntity warehouse = new WarehouseIndexSetEntity();
        when(dataWarehouseBuilder.createWarehouse()).thenReturn(warehouse);

        Node result = nodeFactory.createNode("index", "conn", "pipe", "Data Warehouse");

        assertNotNull(result);
        verify(dataWarehouseBuilder).createWarehouse();
    }

    @Test
    void updateNode_shouldReturnSourceConnectionEntity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        SourceConnectionEntity source = new SourceConnectionEntity();
        entity.setSourceConnectionEntity(source);

        when(sourceBuilder.updateSource(source, "index", "conn", "pipe")).thenReturn(source);

        Node result = nodeFactory.updateNode(entity, "index", "conn", "pipe", "All Source");

        assertNotNull(result);
        verify(sourceBuilder).updateSource(source, "index", "conn", "pipe");
    }

    @Test
    void updateNode_shouldReturnParsingEntity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        when(dataParserBuilder.updateBucket()).thenReturn(new ParsingEntity());

        Node result = nodeFactory.updateNode(entity, "index", "conn", "pipe", "Data Parsing");

        assertNotNull(result);
        verify(dataParserBuilder).updateBucket();
    }

    @Test
    void updateNode_shouldReturnNormalizationEntity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        when(normalizationBuilder.updateNormalization()).thenReturn(new NormalizationEntity());

        Node result = nodeFactory.updateNode(entity, "index", "conn", "pipe", "Data Normalisation");

        assertNotNull(result);
        verify(normalizationBuilder).updateNormalization();
    }

    @Test
    void updateNode_shouldReturnClassificationV2Entity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        when(classificationBuilder.updateClassification()).thenReturn(new ClassificationEntity());

        Node result = nodeFactory.updateNode(entity, "index", "conn", "pipe", "Data Classification");

        assertNotNull(result);
        verify(classificationBuilder).updateClassification();
    }

    @Test
    void updateNode_shouldReturnDataMapperEntity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        when(dataMapperBuilder.updateDataMapper()).thenReturn(new DataMapperEntity());

        Node result = nodeFactory.updateNode(entity, "index", "conn", "pipe", "Data Mapper");

        assertNotNull(result);
        verify(dataMapperBuilder).updateDataMapper();
    }

    @Test
    void updateNode_shouldReturnWarehouseIndexSetEntity() {
        NodeConfigurationDataEntity entity = new NodeConfigurationDataEntity();
        when(dataWarehouseBuilder.updateWarehouse()).thenReturn(new WarehouseIndexSetEntity());

        Node result = nodeFactory.updateNode(entity, "index", "conn", "pipe", "Data Warehouse");

        assertNotNull(result);
        verify(dataWarehouseBuilder).updateWarehouse();
    }
}
