package com.in2it.cats.adapter.v2.creational;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.enums.NodeTypeEnum;
import com.in2it.cats.adapter.v2.entity.Node;

@Component
@RequiredArgsConstructor
public class NodeFactory {

    private final SourceBuilder sourceBuilder;

    private final DataParserBuilder dataParserBuilder;

    private final NormalizationBuilder normalizationBuilder;

    private final ClassificationBuilder classificationBuilder;

    private final DataMapperBuilder dataMapperBuilder;

    private final DataWarehouseBuilder dataWarehouseBuilder;

    public Node cloneNode(NodeConfigurationDataEntity oldnNodeConfiguration, String nodeType) {
        NodeTypeEnum nodeTypeEnum = NodeTypeEnum.fromValue(nodeType);
        Node node = switch (nodeTypeEnum) {
            case ALL_SOURCE -> sourceBuilder.cloneSource(oldnNodeConfiguration.getSourceConnectionEntity());
            case PROCESSOR -> dataParserBuilder.cloneBucket(oldnNodeConfiguration.getParsingEntity());
            case NORMALIZATION ->
                    normalizationBuilder.cloneNormalization(oldnNodeConfiguration.getNormalizationEntity());
            case CLASSICFICATION ->
                    classificationBuilder.cloneClassification(oldnNodeConfiguration.getClassificationV2Entity());
            case DATA_MAPPER -> dataMapperBuilder.cloneDataMapper(oldnNodeConfiguration.getDataMapperEntity());
            case WAREHOUSE -> dataWarehouseBuilder.cloneWarehouse(oldnNodeConfiguration.getWarehouseIndexSetEntity());
        };
        return node;
    }

    public Node createNode(String indexName, String connectionId, String pipelineId, String nodeType) {
        NodeTypeEnum nodeTypeEnum = NodeTypeEnum.fromValue(nodeType);
        Node node = switch (nodeTypeEnum) {
            case ALL_SOURCE -> sourceBuilder.createSource(indexName, connectionId, pipelineId);
            case PROCESSOR -> dataParserBuilder.createBucket();
            case NORMALIZATION -> normalizationBuilder.createNormalization();
            case CLASSICFICATION -> classificationBuilder.createClassification();
            case DATA_MAPPER -> dataMapperBuilder.createDataMapper();
            case WAREHOUSE -> dataWarehouseBuilder.createWarehouse();
        };
        return node;
    }

    public Node updateNode(NodeConfigurationDataEntity oldnNodeConfiguration, String indexName, String connectionId, String pipelineId, String nodeType) {
        NodeTypeEnum nodeTypeEnum = NodeTypeEnum.fromValue(nodeType);
        Node node = switch (nodeTypeEnum) {
            case ALL_SOURCE ->
                    sourceBuilder.updateSource(oldnNodeConfiguration.getSourceConnectionEntity(), indexName, connectionId, pipelineId);
            case PROCESSOR -> dataParserBuilder.updateBucket();
            case NORMALIZATION -> normalizationBuilder.updateNormalization();
            case CLASSICFICATION -> classificationBuilder.updateClassification();
            case DATA_MAPPER -> dataMapperBuilder.updateDataMapper();
            case WAREHOUSE -> dataWarehouseBuilder.updateWarehouse();
        };
        return node;
    }
}
