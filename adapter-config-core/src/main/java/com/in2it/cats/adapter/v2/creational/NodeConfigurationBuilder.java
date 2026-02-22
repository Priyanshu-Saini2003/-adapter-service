package com.in2it.cats.adapter.v2.creational;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.entity.DataMapperEntity;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity;
import com.in2it.cats.adapter.entity.SourceConnectionEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.enums.NodeTypeEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;
import com.in2it.cats.adapter.v2.entity.Node;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;

@Service
@RequiredArgsConstructor
public class NodeConfigurationBuilder {


     private final NodeConfigurationRepository nodeConfigurationRepo;
     

     private final NodeFactory nodeFactory;

     public NodeConfigurationDataEntity cloneNodeConfig(Map<String, Object> nodeDetails,List<Map<String,Object>> links)
    {
        NodeConfigurationDataEntity newNodeConfigurationDataEntity = new NodeConfigurationDataEntity();
        String nodeType = (String) nodeDetails.get(Constants.TYPE);
        String nodeId = (String) nodeDetails.get(Constants.NODE_IDS);

		Optional<NodeConfigurationDataEntity> oldNodeConfigurationDataEntity = nodeConfigurationRepo.findByNodeId(nodeId);
		if(oldNodeConfigurationDataEntity.isPresent()) throw new CatsCustomException(new IllegalArgumentException("Expected new node id found existing one" ), HttpStatus.BAD_REQUEST.toString(), "node.allready.exist");
		String oldnodeId = (String) nodeDetails.get(Constants.OLD_NODE_ID);
        NodeConfigurationDataEntity oldnNodeConfiguration = nodeConfigurationRepo.findByNodeId(oldnodeId).orElseThrow( () -> new CatsCustomException(new IllegalArgumentException("Node is not present in node configuration"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist"));

        newNodeConfigurationDataEntity.setNodeId(nodeId);
        String previousNodeId = PipelineUtil.getPreviousNodeId(nodeId, links);
        Node node =  nodeFactory.cloneNode(oldnNodeConfiguration,nodeType);

        if(nodeType.equalsIgnoreCase(NodeTypeEnum.ALL_SOURCE.getValue())) {
            newNodeConfigurationDataEntity.setSourceConnectionEntity((SourceConnectionEntity)node);
        }else if(nodeType.equalsIgnoreCase(NodeTypeEnum.PROCESSOR.getValue())) {
            ParsingEntity newBucket  = (ParsingEntity) node;
            newBucket.setPreviousNodeId(previousNodeId);
            newNodeConfigurationDataEntity.setParsingEntity(newBucket);
            newNodeConfigurationDataEntity.setPreviousNodeId(previousNodeId);
        }
        else if(nodeType.equalsIgnoreCase(NodeTypeEnum.NORMALIZATION.getValue())){
            newNodeConfigurationDataEntity.setNormalizationEntity((NormalizationEntity)node);
            newNodeConfigurationDataEntity.setPreviousNodeId(previousNodeId);
        }else if(nodeType.equalsIgnoreCase(NodeTypeEnum.CLASSICFICATION.getValue()))
        {
//            newNodeConfigurationDataEntity.setClassificationEntity((ClassificationEntity)node);
        	newNodeConfigurationDataEntity.setClassificationV2Entity((ClassificationV2Entity)node);
            newNodeConfigurationDataEntity.setPreviousNodeId(previousNodeId);
        }else if(nodeType.equalsIgnoreCase(NodeTypeEnum.WAREHOUSE.getValue())){
            newNodeConfigurationDataEntity.setWarehouseIndexSetEntity((WarehouseIndexSetEntity)node);
        }else if(nodeType.equalsIgnoreCase(NodeTypeEnum.DATA_MAPPER.getValue()))
        {
            DataMapperEntity newDataMapper = (DataMapperEntity)node;
            newDataMapper.setPreviousNodeId(previousNodeId);
            newNodeConfigurationDataEntity.setDataMapperEntity(newDataMapper);
            newNodeConfigurationDataEntity.setPreviousNodeId(previousNodeId);
        }
        newNodeConfigurationDataEntity.setAction(oldnNodeConfiguration.getAction());
        newNodeConfigurationDataEntity.setSampleIndexName(oldnNodeConfiguration.getSampleIndexName());

        newNodeConfigurationDataEntity  = nodeConfigurationRepo.save(newNodeConfigurationDataEntity);
        return newNodeConfigurationDataEntity;
    }


    public NodeConfigurationDataEntity updateNodeConfig(Map<String, Object> nodesData, String connectionId, String pipelineId)
    {
        NodeConfigurationDataEntity  nodeConfigurationData= null;
        String nodeId = (String) nodesData.get(Constants.NODE_IDS);
            String type = (String) nodesData.get("type");
            Optional<NodeConfigurationDataEntity> existNodeConfigurationData = nodeConfigurationRepo.findByNodeId(nodeId);
            if(!existNodeConfigurationData.isEmpty())
            {
                String indexName = PipelineUtil.getIndexName(nodesData);
                nodeConfigurationData = existNodeConfigurationData.get();
                Node node =  nodeFactory.updateNode(nodeConfigurationData,indexName,connectionId,pipelineId,type);
                nodeConfigurationData.setSourceConnectionEntity((SourceConnectionEntity)node);
                nodeConfigurationData.setSampleIndexName(indexName);
                nodeConfigurationData.setPipelineId(pipelineId);
                nodeConfigurationRepo.save(nodeConfigurationData);

            }

        return nodeConfigurationData;
    }

    public NodeConfigurationDataEntity createNodeConfig(Map<String, Object> nodesData, String connectionId, String pipelineId)
    {
            NodeConfigurationDataEntity nodeConfigurationData = new NodeConfigurationDataEntity();
            String nodeId = (String) nodesData.get(Constants.NODE_IDS);
            String type = (String) nodesData.get("type");
            Optional<NodeConfigurationDataEntity> existNodeConfigurationData = nodeConfigurationRepo.findByNodeId(nodeId);
            if(existNodeConfigurationData.isEmpty())
            {
                String indexName = PipelineUtil.getIndexName(nodesData);
                Node node =  nodeFactory.createNode(indexName,connectionId,pipelineId,type);
                nodeConfigurationData.setPreviousNodeId("");
                nodeConfigurationData.setSampleIndexName(indexName);
                nodeConfigurationData.setNodeId(nodesData.get("id").toString());
                nodeConfigurationData.setPipelineId(pipelineId);
                nodeConfigurationData.setAction("source");
                nodeConfigurationData.setSourceConnectionEntity((SourceConnectionEntity)node);
                nodeConfigurationRepo.save(nodeConfigurationData);
            }
            return nodeConfigurationData;
    }



}
