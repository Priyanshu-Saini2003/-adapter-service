package com.in2it.cats.adapter.v2.creational;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;

@Component
@RequiredArgsConstructor
public class PipelineBuilder {


    private final PipelineRepository pipelineRepository;

    private final NodeConfigurationRepository nodeConfigurationRepo;

    private final SourceConnectorRepo sourceConnectorRepo;

    private final SequenceGeneratorConfig sequenceGenerator;

    private final NodeConfigurationBuilder nodeConfigurationBuilder;
    
    public PipelineEntity clone(PipelineDTO pipelineDTO)
    {
        PipelineEntity pipelineEntity = new PipelineEntity();
        PipelineEntity existingPipeline = pipelineRepository.findByPipelineId(pipelineDTO.getPipelineId());
        if(existingPipeline == null) throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_NOT_FOUND), HttpStatus.BAD_REQUEST.toString(), "error.fetching.source.connector");

        if (ConnectionStatusEnum.DRAFT.getValue().equals(existingPipeline.getPipelineStatus())) {
            deleteUnusedConfigNode(pipelineDTO.getPipelineId());
        }

        BeanUtils.copyProperties(pipelineDTO, pipelineEntity);

        SourceConnector connector = sourceConnectorRepo.findByConnectionID(pipelineDTO.getConnectionId());
        if (connector == null) throw new CatsCustomException(new IllegalArgumentException(Constants.WRONG_CONNECTION_ID), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.fetching.source.connector");

        String newPipelineId = genratePipelineId(connector.getConnectionName());
        String indexName = cloneNodeConfigList(pipelineDTO.getNodes(),pipelineDTO.getLinks());
        pipelineEntity.setPipelineId(newPipelineId);
        pipelineEntity.setConnectionId(pipelineDTO.getConnectionId());
        pipelineEntity.setIndexName(indexName);
        pipelineEntity.setPipelineStatus(PipelineUtil.getPipelineStatus(pipelineDTO));
        pipelineEntity.setReferenceId(pipelineDTO.getPipelineId());
        pipelineEntity.setCreatedDate(System.currentTimeMillis());
        pipelineEntity.setUpdatedDate(System.currentTimeMillis());
        pipelineRepository.save(pipelineEntity);

        return pipelineEntity;
    }
    // create new pipeline and update pipeline
    public PipelineEntity update(PipelineDTO pipelineDTO,PipelineEntity existingPipeline)
    {
        existingPipeline.setPipelineName(pipelineDTO.getPipelineName());
        existingPipeline.setConnectionId(pipelineDTO.getConnectionId());

        if (pipelineDTO.getNodes() != null && !pipelineDTO.getNodes().isEmpty()) {
            existingPipeline.setNodes(pipelineDTO.getNodes());
        }
        if (pipelineDTO.getLinks() != null && !pipelineDTO.getLinks().isEmpty()) {
            existingPipeline.setLinks(pipelineDTO.getLinks());
        }
        if (pipelineDTO.getUpdatedBy() != null && !pipelineDTO.getUpdatedBy().isEmpty()) {
            existingPipeline.setUpdatedBy(pipelineDTO.getUpdatedBy());
        }
        existingPipeline.setPipelineStatus(PipelineUtil.getPipelineStatus(pipelineDTO));
        String indexName = updateNodeConfigList(pipelineDTO.getNodes(), pipelineDTO.getConnectionId(), pipelineDTO.getPipelineId());
        existingPipeline.setIndexName(indexName);
        existingPipeline.setUpdatedDate(System.currentTimeMillis());
        if (pipelineDTO.getStandard() != null && !pipelineDTO.getStandard().isEmpty()) {
            existingPipeline.setStandard(pipelineDTO.getStandard());
            existingPipeline.setStage(pipelineDTO.getStage());
            String newVersion = PipelineUtil.createVersion(pipelineDTO.getVersion(), pipelineDTO.getStandard());
            existingPipeline.setVersion(newVersion);
            existingPipeline.setVersionAndStage(newVersion + "-" + pipelineDTO.getStage());
        } else if (pipelineDTO.getStage() != null && !pipelineDTO.getStage().isEmpty()) {
            existingPipeline.setStage(pipelineDTO.getStage());
            existingPipeline.setVersionAndStage(existingPipeline.getVersion() + "-" + pipelineDTO.getStage());
        }
        PipelineEntity pipelineEntity2 = pipelineRepository.save(existingPipeline);
        currentPipeline(existingPipeline.getGroupId());
        return existingPipeline;
    }

    public PipelineEntity create(PipelineDTO pipelineDTO)
    {
            PipelineEntity pipelineEntity = new PipelineEntity();
            BeanUtils.copyProperties(pipelineDTO, pipelineEntity);
            SourceConnector connector = sourceConnectorRepo.findByConnectionID(pipelineDTO.getConnectionId());
            if (connector == null) {
                throw new CatsCustomException(new IllegalArgumentException(Constants.WRONG_CONNECTION_ID), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.fetching.source.connector");
            }

            String newPipelineId = genratePipelineId(connector.getConnectionName());
            pipelineEntity.setPipelineId(newPipelineId);
            pipelineEntity.setPipelineStatus(PipelineUtil.getPipelineStatus(pipelineDTO));

             String indexName = createNodeConfigList(pipelineDTO.getNodes(),pipelineDTO.getConnectionId(),newPipelineId);
            pipelineEntity.setIndexName(indexName);
            long currentTimeMillis = System.currentTimeMillis();
            pipelineEntity.setCreatedDate(currentTimeMillis);
            pipelineEntity.setUpdatedDate(currentTimeMillis);
            pipelineEntity.setVersion(Constants.DEFAULT_VERSION);
            pipelineEntity.setCurrentTag(true);
            pipelineEntity.setGroupId(newPipelineId);

            PipelineEntity pipelineEntity2 = pipelineRepository.save(pipelineEntity);

            return pipelineEntity2;
    }


    
    private String currentPipeline(String groupId) {

        List<PipelineEntity> allPipelines = pipelineRepository.findAllByGroupId(groupId)
                .stream()
                .peek(p -> p.setCurrentTag(false))
                .toList();

        pipelineRepository.saveAll(allPipelines);

        //2.Filter parent pipelines (referenceId == null or empty)
        List<PipelineEntity> parentPipelines = allPipelines.stream().filter(p -> p.getReferenceId() == null || p.getReferenceId().isEmpty()).toList();
        if(parentPipelines.size()>1){
            throw new CatsCustomException(new IllegalArgumentException(Constants.MULTIPLE_PIPELINE_EXIST), HttpStatus.BAD_REQUEST.toString(), "mutliple.pipelines");
        }
        // 3. pipeline with Stage = live and Status = live
        List<PipelineEntity> liveLivePipeline = parentPipelines.stream().filter(p -> ConnectionStatusEnum.LIVE.getValue().equalsIgnoreCase(p.getStage()) && p.getPipelineStatus() != null && ConnectionStatusEnum.LIVE.getValue().equalsIgnoreCase(p.getPipelineStatus())).toList();

        if (!liveLivePipeline.isEmpty()) {
            liveLivePipeline.stream().map(pipeline->{
            pipeline.setCurrentTag(true);
            pipelineRepository.save(pipeline);
            return pipeline.getPipelineId();
            });
        }

        //4. multiple pipeline with Stage = live and Status = live so it will get the latest one with updatedDate
        Optional<PipelineEntity> latestlivePipeline=allPipelines.stream().filter(p -> ConnectionStatusEnum.LIVE.getValue().equalsIgnoreCase(p.getStage()) && p.getPipelineStatus() != null && ConnectionStatusEnum.LIVE.getValue().equalsIgnoreCase(p.getPipelineStatus())).max(Comparator.comparingLong(PipelineEntity::getUpdatedDate));
        if (latestlivePipeline.isPresent()) {
            PipelineEntity latest = latestlivePipeline.get();
            latest.setCurrentTag(true);
            pipelineRepository.save(latest);
            return latest.getPipelineId();
        }

        //5. If no live/live get the most recently edited parent pipeline by updatedDate
        Optional<PipelineEntity> latestEditedParentPipeline = allPipelines.stream().max(Comparator.comparingLong(PipelineEntity::getUpdatedDate));

        if (latestEditedParentPipeline.isPresent()) {
            PipelineEntity latest = latestEditedParentPipeline.get();
            latest.setCurrentTag(true);
            pipelineRepository.save(latest);
            return latest.getPipelineId();
        }
        return null;
    }
    
   private void deleteUnusedConfigNode(String pipelineId) {
        PipelineEntity pipelineNodes = pipelineRepository.findByPipelineId(pipelineId);
        if(pipelineNodes!=null) {
            List<String> nodeIdsToDelete = nodeConfigurationRepo.findByPipelineId(pipelineId)
                    .stream()
                    .filter(nodes -> pipelineNodes.getNodes().stream().noneMatch(node -> node.get(Constants.NODE_IDS).equals(nodes.getNodeId())))
                    .map(NodeConfigurationDataEntity::getNodeId).toList();

            nodeConfigurationRepo.deleteByNodeIdIn(nodeIdsToDelete);
        }
    }

    private String genratePipelineId(String connectionName){
        String pipeLineNamePrefix = Constants.PIPELINE_PREF+connectionName.substring(0,3)+"-";
        String newPipelineId = sequenceGenerator.generateId(Constants.ELASTIC_SEQUENCE, Constants.PIPELINE_ID, pipeLineNamePrefix, true);
        return newPipelineId;
    }

    private String cloneNodeConfigList(List<Map<String, Object>> allNodesDetails,List<Map<String,Object>> links) {
        String indexName = "";
        for (Map<String, Object> nodeDetails : allNodesDetails) {
            NodeConfigurationDataEntity nodeConfigurationDataEntity = nodeConfigurationBuilder.cloneNodeConfig(nodeDetails,links);
            if(nodeConfigurationDataEntity.getAction().equalsIgnoreCase("source"))
            {
                indexName = nodeConfigurationDataEntity.getSourceConnectionEntity().getIndexName();
            }
        }
        return indexName;
    }

    private String createNodeConfigList(List<Map<String, Object>> allNodesDetails, String connectionId, String pipelineId) {
        String indexName = "";
        for (Map<String, Object> sourceNode : allNodesDetails) {
            NodeConfigurationDataEntity nodeConfigurationDataEntity = nodeConfigurationBuilder.createNodeConfig(sourceNode,connectionId,pipelineId);
            if(nodeConfigurationDataEntity.getAction().equalsIgnoreCase("source"))
            {
                indexName = nodeConfigurationDataEntity.getSourceConnectionEntity().getIndexName();
            }
        }
        return indexName;
    }

    private String updateNodeConfigList(List<Map<String, Object>> allNodesDetails, String connectionId, String pipelineId) {
        String indexName = "";

        for (Map<String, Object> sourceNode : allNodesDetails) {

            NodeConfigurationDataEntity nodeConfigurationDataEntity = nodeConfigurationBuilder.updateNodeConfig(sourceNode,connectionId,pipelineId);
            if(nodeConfigurationDataEntity.getAction().equalsIgnoreCase("source"))
            {
                indexName = nodeConfigurationDataEntity.getSourceConnectionEntity().getIndexName();
            }
        }
        return indexName;
    }
    
}
