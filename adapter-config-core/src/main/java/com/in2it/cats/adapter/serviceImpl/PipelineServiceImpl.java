package com.in2it.cats.adapter.serviceImpl;

import static com.in2it.cats.adapter.constant.Constants.DATA_MAPPER;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.in2it.cats.adapter.entity.*;
import com.in2it.cats.adapter.repo.v2.IserveCiDetailsMappingRepository;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.elasticsearch.client.RestHighLevelClient;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
import com.in2it.cats.adapter.dto.NormalizationMasterDTO;
import com.in2it.cats.adapter.dto.ParsingLogicTypeDTO;
import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.ProcessingRule;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.dto.ScriptParsingConfigDTO;
import com.in2it.cats.adapter.dto.VersionDropDownDTO;
import com.in2it.cats.adapter.enums.ApplicationNameEnum;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.enums.NodeTypeEnum;
import com.in2it.cats.adapter.enums.StageEnum;
import com.in2it.cats.adapter.enums.StandardEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConfigData;
import com.in2it.cats.adapter.master.entity.CustomApplicationInfoEntity;
import com.in2it.cats.adapter.master.entity.IserveCiDetailsMappingEntity;
import com.in2it.cats.adapter.master.entity.ParsingLogicTypeEntiy;
import com.in2it.cats.adapter.master.entity.SchemaDetailsMaster;
import com.in2it.cats.adapter.repo.ClassificationRepository;
import com.in2it.cats.adapter.repo.ConfigDataRepository;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.CustomApplicationInfoRepository;
import com.in2it.cats.adapter.repo.DataClassificationRepository;
import com.in2it.cats.adapter.repo.DataMapperRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.NodeDetailsRepository;
import com.in2it.cats.adapter.repo.NormalizationRepository;
import com.in2it.cats.adapter.repo.NormalizeHeaderRepository;
import com.in2it.cats.adapter.repo.ParserTypeMasterDataRepository;
import com.in2it.cats.adapter.repo.ParsingLogicTypeRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.SchemaDetailsMasterRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.SourceConnectorRepository;
import com.in2it.cats.adapter.repo.StreamRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.repo.v2.ClassificationV2Repository;
import com.in2it.cats.adapter.repo.v2.EventClassificationRepository;
import com.in2it.cats.adapter.repo.v2.ParsingRepository;
import com.in2it.cats.adapter.service.PipelineService;
import com.in2it.cats.adapter.service.ScdfIntegrationService;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity.Schema;
import com.in2it.cats.adapter.v2.entity.DataScriptEntity;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;


@Service
@RequiredArgsConstructor
public class PipelineServiceImpl implements PipelineService {
    private static final Logger logger = LoggerFactory.getLogger(PipelineServiceImpl.class);

    private final ParsingRepository parsingRepository;

    private final PipelineRepository pipelineRepository;

    private final SourceConnectorRepository sourceConnectorRepository;

    private final ParsingLogicTypeRepository parsingLogicTypeRepository;

    private final ModelMapper mapper;

    private final StreamRepository streamRepository;

    private final ScdfIntegrationService scdfIntegrationService;

    private final SourceConnectorRepo sourceConnectorRepo;

    private final CustomApplicationInfoRepository customApplicationInfoRepository;

    private final SequenceGeneratorConfig sequenceGenerator;

    private final NodeConfigurationRepository nodeConfigurationRepo;

    private final WarehouseIndexSetRepository warehouseIndexSetRepository;

    private final ConfigDataRepository configDataRepository;

    private final NormalizationRepository normalizationRepository;

    private final SchemaDetailsMasterRepository schemaDetailsMasterRepository;

    private final DataMapperRepository dataMapperRepository;

    private final ClassificationV2Repository classificationV2Repository;

    private final EventClassificationRepository eventClassificationRepository;

    private final ObjectMapper objectMapper;

    private final IserveCiDetailsMappingRepository iserveCiDetailsMappingRepository;

    @Value("${scdf.kafka.ip}")
    private String scdfKafkaIP;
    @Value("${spring.data.elasticsearch.cluster-nodes}")
    private String clusterNodes;
    @Value("${spring.data.elasticsearch.cluster-name}")
    private String clusterName;
    @Value("${spring.elasticsearch.username}")
    private String clusterUserName;
    @Value("${spring.elasticsearch.password}")
    private String clusterUserPassword;
    @Value("${spring.redis.sentinel.master:defaultMaster}")
    private String sentinelMaster;
    @Value("${spring.redis.sentinel.nodes:defaultNode}")
    private String sentinelNodes;
    @Value("${spring.redis.password:defaultPassword}")
    private String sentinelPassword;
    @Value("${event.tracker.topic}")
    private String eventTrackerTopic;
    @Value("${elasticsearch.auth.enabled}")
    private boolean authEnabled;
    @Value("${security.encryption.key}")
    private String base64Key;

    /**
     * This method take pipeline name as argument and return true if the name is
     * unique otherwise return false.
     */
    @Override
    public boolean isUniquePipelineName(String pipelineName) {
        return !pipelineRepository.existsByPipelineNameAllIgnoreCase(pipelineName);
    }

    /**
     * This method returns all parsing logic types.
     */
    @Override
    public List<ParsingLogicTypeDTO> getAllParsingLogicType() {
        List<ParsingLogicTypeEntiy> parsingLogicTypes = parsingLogicTypeRepository.findAll();
        return parsingLogicTypes.stream().map(parsingLogicType -> mapper.map(parsingLogicType, ParsingLogicTypeDTO.class)).toList();
    }


    /**
     * This API is used to pause the pipeline.
     *
     * @param pipelineId the ID of the pipeline to stop
     * @return a ResponseDTO indicating the operation result
     */
    @Override
    public ResponseDTO stopPipeline(String pipelineId) {

        PipelineEntity pipeline = pipelineRepository.findByPipelineId(pipelineId);
        if (pipeline == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_CANNOT_BE_NULL), HttpStatus.NOT_FOUND.toString(), "object.not.null");
        }

        String connectionId = pipeline.getConnectionId();
        if (connectionId == null || connectionId.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.CONNECTION_ID_CANNOT_BE_NULL), HttpStatus.NOT_FOUND.toString(), "object.not.null");
        }

        List<StreamInfoEntity> streamInfoList = streamRepository.findAllByConnectionId(connectionId);
        if (streamInfoList == null || streamInfoList.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.STREAM_CANNOT_BE_NULL), HttpStatus.NOT_FOUND.toString(), "object.not.null");
        }

        for (StreamInfoEntity streamInfo : streamInfoList) {
            String streamName = streamInfo.getStreamName();
            if (streamName == null || streamName.isEmpty()) {
                throw new CatsCustomException(new IllegalArgumentException(Constants.STREAM_NAME_CANNOT_BE_NULL), HttpStatus.NOT_FOUND.toString(), "object.not.null");
            }

            logger.info("Attempting to undeploy stream: {}", streamName);
            scdfIntegrationService.unDeployStream(streamName);
            logger.info("Stream undeployed successfully: {}", streamName);

            streamInfo.setDeploy(false);
            streamRepository.save(streamInfo);
        }

        pipeline.setPipelineStatus(ConnectionStatusEnum.PAUSED.getValue());

        pipelineRepository.save(pipeline);

        HashMap<String, String> response = new HashMap<>();
        response.put(Constants.MESSAGE_FOR_PIPELINE, "Stream undeployed successfully.");
        logger.info("Pipeline stopped successfully for pipelineId: {}", pipelineId);

        return new ResponseDTO(true, response, null);
    }

    /**
     * These method is used to save the pipeline
     *
     * @param pipelineDTO,
     * @return
     */
    @Override
    public ResponseDTO savePipeline(PipelineDTO pipelineDTO, Boolean isClone) {
        if (pipelineDTO == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_CANNOT_BE_NULL), HttpStatus.BAD_REQUEST.toString(), "object.not.null");
        }

        String connectionStatus = null;
        if (((String) pipelineDTO.getNodes().get(pipelineDTO.getNodes().size() - 1).get(Constants.TYPE)).equalsIgnoreCase(NodeTypeEnum.WAREHOUSE.getValue())) {
            connectionStatus = ConnectionStatusEnum.SAVED.getValue();
        } else {
            connectionStatus = ConnectionStatusEnum.DRAFT.getValue();
        }

        if (isClone) {
            PipelineEntity existingPipeline = pipelineRepository.findByPipelineId(pipelineDTO.getPipelineId());
            if (existingPipeline == null)
                throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_NOT_FOUND), HttpStatus.BAD_REQUEST.toString(), "error.fetching.source.connector");

            if (ConnectionStatusEnum.DRAFT.getValue().equals(existingPipeline.getPipelineStatus())) {
                deleteUnusedConfigNode(pipelineDTO.getPipelineId());
            }

            String pipelineId = saveClonedPipeline(pipelineDTO, connectionStatus);
            Map<String, Object> finalResponse = new HashMap<>();
            finalResponse.put(Constants.PIPELINE_ID_CREATED, pipelineId);
            finalResponse.put(Constants.MESSAGE_FOR_PIPELINE, Constants.PIPELINE_CLONED_SUCCESSFULLY);
            finalResponse.put(Constants.DESCRIPTION_FOR_INDEX, Constants.PIPELINE_SUCCESS_DESCRIPTION);
            return new ResponseDTO(true, finalResponse, null);
        }

        if (pipelineDTO.getPipelineId() != null && !pipelineDTO.getPipelineId().isEmpty()) {
            PipelineEntity existingPipeline = pipelineRepository.findByPipelineId(pipelineDTO.getPipelineId());
            if (existingPipeline != null) {
                if (pipelineDTO.getPipelineName() != null && !pipelineDTO.getPipelineName().isEmpty()) {
                    existingPipeline.setPipelineName(pipelineDTO.getPipelineName());
                }
                if (pipelineDTO.getConnectionId() != null && !pipelineDTO.getConnectionId().isEmpty()) {
                    existingPipeline.setConnectionId(pipelineDTO.getConnectionId());
                }
                if (pipelineDTO.getConnectionId() != null && !pipelineDTO.getConnectionId().isEmpty()) {
                    existingPipeline.setConnectionId(pipelineDTO.getConnectionId());
                }

                if (pipelineDTO.getNodes() != null && !pipelineDTO.getNodes().isEmpty()) {
                    existingPipeline.setNodes(pipelineDTO.getNodes());
                }
                if (pipelineDTO.getLinks() != null && !pipelineDTO.getLinks().isEmpty()) {
                    existingPipeline.setLinks(pipelineDTO.getLinks());
                }
                if (pipelineDTO.getUpdatedBy() != null && !pipelineDTO.getUpdatedBy().isEmpty()) {
                    existingPipeline.setUpdatedBy(pipelineDTO.getUpdatedBy());
                }
                existingPipeline.setPipelineStatus(connectionStatus);
                String indexName = saveSource(pipelineDTO.getNodes(), pipelineDTO.getConnectionId(), pipelineDTO.getPipelineId());
                existingPipeline.setIndexName(indexName);
                existingPipeline.setUpdatedDate(System.currentTimeMillis());
                if (pipelineDTO.getStandard() != null && !pipelineDTO.getStandard().isEmpty()) {
                    existingPipeline.setStandard(pipelineDTO.getStandard());
                    existingPipeline.setStage(pipelineDTO.getStage());
                    String newVersion = createVersion(pipelineDTO.getVersion(), pipelineDTO.getStandard());
                    existingPipeline.setVersion(newVersion);
                    existingPipeline.setVersionAndStage(newVersion + "-" + pipelineDTO.getStage());
                } else if (pipelineDTO.getStage() != null && !pipelineDTO.getStage().isEmpty()) {
                    existingPipeline.setStage(pipelineDTO.getStage());
                    existingPipeline.setVersionAndStage(existingPipeline.getVersion() + "-" + pipelineDTO.getStage());
                }
                pipelineRepository.save(existingPipeline);
                currentPipeline(existingPipeline.getGroupId());

                Map<String, Object> finalResponse = new HashMap<>();
                finalResponse.put(Constants.PIPELINE_ID_CREATED, existingPipeline.getPipelineId());
                finalResponse.put(Constants.MESSAGE_FOR_PIPELINE, Constants.PIPELINE_UPDATED_SUCCESSFULLY);
                finalResponse.put(Constants.DESCRIPTION_FOR_INDEX, Constants.PIPELINE_SUCCESS_DESCRIPTION);
                return new ResponseDTO(true, finalResponse, null);
            }
        }

        PipelineEntity pipelineEntity = new PipelineEntity();
        BeanUtils.copyProperties(pipelineDTO, pipelineEntity);
        SourceConnector connector = sourceConnectorRepo.findByConnectionID(pipelineDTO.getConnectionId());
        if (connector == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.WRONG_CONNECTION_ID), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.fetching.source.connector");
        }

        String newPipelineId = genratePipelineId(connector.getConnectionName());
        pipelineEntity.setPipelineId(newPipelineId);
        pipelineEntity.setPipelineStatus(connectionStatus);

        String indexName = saveSource(pipelineDTO.getNodes(), pipelineDTO.getConnectionId(), newPipelineId);
        pipelineEntity.setIndexName(indexName);
        long currentTimeMillis = System.currentTimeMillis();
        pipelineEntity.setCreatedDate(currentTimeMillis);
        pipelineEntity.setUpdatedDate(currentTimeMillis);
        pipelineEntity.setVersion(Constants.DEFAULT_VERSION);
        pipelineEntity.setCurrentTag(true);
        pipelineEntity.setGroupId(newPipelineId);

        pipelineRepository.save(pipelineEntity);

        Map<String, Object> finalResponse = new HashMap<>();
        finalResponse.put(Constants.PIPELINE_ID_CREATED, newPipelineId);
        finalResponse.put(Constants.MESSAGE_FOR_PIPELINE, Constants.PIPELINE_CREATED_SUCCESSFULLY);
        finalResponse.put(Constants.DESCRIPTION_FOR_INDEX, Constants.PIPELINE_SUCCESS_DESCRIPTION);
        return new ResponseDTO(true, finalResponse, null);
    }


    private String saveSource(List<Map<String, Object>> allNodesData, String connectionId, String pipelineId) {
        String indexName = "";
        for (Map<String, Object> sourceNode : allNodesData) {
            String nodeId = (String) sourceNode.get(Constants.NODE_IDS);

            String type = (String) sourceNode.get("type");
            if (nodeId != null && type.equalsIgnoreCase("All Source")) {

                indexName = getIndexName(sourceNode);
                Optional<NodeConfigurationDataEntity> nodeConfigurationData = nodeConfigurationRepo.findByNodeId(nodeId);
                if (!nodeConfigurationData.isEmpty()) {
                    NodeConfigurationDataEntity nodeConfigurationData2 = nodeConfigurationData.get();
                    SourceConnectionEntity sourceConnection1 = nodeConfigurationData2.getSourceConnectionEntity();

                    SourceConnectionEntity sourceConnection = sourceConnectorRepository.findById(sourceConnection1.getId()).get();
                    sourceConnection.setIndexName(indexName);
                    sourceConnection.setConnectionId(connectionId);
                    sourceConnection.setPipelineId(pipelineId);
                    SourceConnectionEntity savedSourceConnection = sourceConnectorRepository.save(sourceConnection);
                    nodeConfigurationData2.setSourceConnectionEntity(savedSourceConnection);
                    nodeConfigurationData2.setPipelineId(pipelineId);
                    nodeConfigurationRepo.save(nodeConfigurationData2);
                    break;
                } else {
                    NodeConfigurationDataEntity nodeConfigurationData2 = new NodeConfigurationDataEntity();
                    SourceConnectionEntity sourceConnection = new SourceConnectionEntity();
                    sourceConnection.setIndexName(indexName);
                    sourceConnection.setConnectionId(connectionId);
                    sourceConnection.setPipelineId(pipelineId);
                    SourceConnectionEntity savedSourceConnection = sourceConnectorRepository.save(sourceConnection);
                    nodeConfigurationData2.setPreviousNodeId("");


                    nodeConfigurationData2.setNodeId(sourceNode.get("id").toString());
                    nodeConfigurationData2.setPipelineId(pipelineId);
                    nodeConfigurationData2.setAction("source");
                    nodeConfigurationData2.setSourceConnectionEntity(savedSourceConnection);
                    nodeConfigurationRepo.save(nodeConfigurationData2);
                    break;
                }
            }
        }
        return indexName;
    }


    private String getIndexName(Map<String, Object> sourceNode) {
        String indexName;
        try {
            Map<String, Object> customNodeProperties = (Map<String, Object>) sourceNode.get("custom_node_properties");
            Map<String, Object> properties = (Map<String, Object>) customNodeProperties.get("property");
            indexName = (String) properties.get("index_name");
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "custom.node.properties");
        }
        return indexName;
    }

    public List<Map<String, Object>> paginateList(List<Map<String, Object>> list, int page, int size) {
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, list.size());

        if (fromIndex >= list.size()) {
            return Collections.emptyList();
        }
        return list.subList(fromIndex, toIndex);
    }

    @Override
    public ResponseDTO publishPipeline(String pipelineId) {
        HashMap<String, Object> response = new HashMap<>();
        PipelineEntity pipelineEntity = pipelineRepository.findByPipelineId(pipelineId);
        if (pipelineEntity != null) {
            if (pipelineEntity.getPipelineStatus().equals(ConnectionStatusEnum.NOT_STARTED.getValue())) {
                return new ResponseDTO(false, "pipeline already in NOT STARTED stage", null);
            }
            if (!pipelineEntity.getPipelineStatus().equals(ConnectionStatusEnum.SAVED.getValue())) {
                throw new CatsCustomException(new IllegalArgumentException("Pipeline with status SAVED can only be published"), HttpStatus.NOT_FOUND.toString(), "publish.failed");
            }


            List<Map<String, Object>> nodesDetails = pipelineEntity.getNodes();
            String streamName = pipelineEntity.getPipelineName();
            String streamId = pipelineEntity.getPipelineId();
            String connectionId = pipelineEntity.getConnectionId();
            List<String> streamDef = new ArrayList<>();
            for (Map<String, Object> nodesValue : nodesDetails) {
                String nodeId = (String) nodesValue.get(Constants.NODE_IDS);
                String nodeName = (String) nodesValue.get(Constants.NAME);
                if (nodeName != null && nodeName.equalsIgnoreCase(Constants.PROCESSOR)) {
                    NodeConfigurationDataEntity nodeconfig = nodeConfigurationRepo.findByNodeId(nodeId).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(Constants.NODE_ID_NOT_EXIST), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));
                    ParsingEntity parsingEntity = nodeconfig.getParsingEntity();
                    ApplicationNameEnum parserType =null;

                    if (parsingEntity != null ) {

                        String pattern= parsingEntity.getParser().getGrokPattern();
                        if ("##JSON_PARSER##".equals(pattern)) {
                            parserType = ApplicationNameEnum.JSON_PROCESSOR;
                        }else{
                            parserType = ApplicationNameEnum.PROCESSOR;
                        }
                    }

                    streamDef.add(nodeId + ": " + getRegisteredApplicationNameByApplicationType(parserType));
                } else if (nodeName != null && nodeName.equalsIgnoreCase(Constants.NORMALIZATION)) {
                    streamDef.add(nodeId + ": " + getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.NORMALIZATION));
                } else if (nodeName != null && nodeName.equalsIgnoreCase(Constants.CLASSICFICATION)) {
                    streamDef.add(nodeId + ": " + getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.CLASSICFICATION));
                } else if (nodeName != null && nodeName.equalsIgnoreCase(DATA_MAPPER)) {
                    streamDef.add(nodeId + ": " + getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.DATA_MAPPER));
                } else if (nodeName != null && nodeName.equalsIgnoreCase(Constants.PRE_CONFIGURED)) {
                    streamDef.add(nodeId + ": " + getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.SOURCE_ELASTIC));
                } else if (nodeName != null && nodeName.equalsIgnoreCase(Constants.WAREHOUSE)) {
                    streamDef.add(nodeId + ": " + getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.SINK_ELASTIC));
                }else if (nodeName != null && nodeName.equalsIgnoreCase(Constants.DATA_SCRIPT)) {
                    streamDef.add(nodeId + ": " + getRegisteredApplicationNameByApplicationType(ApplicationNameEnum.SCRIPT_PROCESSOR));
                }
            }

            String streamDesc = "";

            boolean isCreated = false;
            try {
                isCreated = scdfIntegrationService.createStream(streamId, streamDef, streamDesc, false);
            } catch (Exception e) {
                throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "core.srv.issue");
            }
            if (isCreated) {
                pipelineEntity.setPipelineId(pipelineId);
                pipelineEntity.setConnectionId(connectionId);
                pipelineEntity.setApplicationNames(streamDef);
                pipelineEntity.setStreamDescription(streamDesc);
                pipelineEntity.setStreamDefinition(streamDef.toString());
                pipelineEntity.setDeploy(false);
                pipelineEntity.setStreamName(streamName);
                pipelineEntity.setLastPauseTime(System.currentTimeMillis());


                pipelineEntity.setPipelineStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
                pipelineRepository.save(pipelineEntity);
                // logic to save list of pipeline stream add in stream info.

                response.put("status", true);
                response.put("message", "Pipeline Published Sucessfully!");
                response.put("descrpiton", "Your pipeline has been publish.You can now start pipeline to begin data processing");
                return new ResponseDTO(true, response, null);
            } else {
                response.put("status", false);
                response.put("message", "Pipeline Not Published!");
                response.put("descrpiton", "Your pipeline has been not publish.");
                return new ResponseDTO(false, response, null);
            }
        } else {
            throw new CatsCustomException(new RuntimeException("Pipeline Id is does not exist."), HttpStatus.BAD_REQUEST.toString(), "pipeline.id.error");
        }
    }

    public String getRegisteredApplicationNameByApplicationType(ApplicationNameEnum applicationName) {

        CustomApplicationInfoEntity customApplicationInfoEntity = customApplicationInfoRepository.findByApplicationName(applicationName.getValue());

        return customApplicationInfoEntity.getRegisteredApplicationName();
    }

    /**
     * This method take pipeline id, node id and node type and delete the node.
     */
    @Override
    public ResponseDTO deleteNode(String pipelineId, String nodeId) {
        PipelineEntity pipeline = pipelineRepository.findByPipelineId(pipelineId);
        if (pipeline == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_NOT_FOUND), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
        }

        List<Map<String, Object>> nodes = pipeline.getNodes();
        if (nodes == null || nodes.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.NODE_IS_NULL), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
        }

        List<Map<String, Object>> links = pipeline.getLinks();
        if (links == null || links.isEmpty()) {
            deleteNodeFromRepository(nodeId);
        } else {

            Set<String> nodesToRemove = new HashSet<>();
            findForwardConnectedNodes(nodeId, links, nodesToRemove);

            List<Map<String, Object>> linksToRemove = new ArrayList<>();

            for (Map<String, Object> link : links) {
                String from = link.get(Constants.FROM).toString();
                String to = link.get(Constants.TO) != null ? link.get(Constants.TO).toString() : null;
                if (nodesToRemove.contains(from) || (to != null && nodesToRemove.contains(to))) {
                    linksToRemove.add(link);
                }
            }

            for (Map<String, Object> node : nodes) {
                String nodeIdToDelete = node.get(Constants.NODE_IDS).toString();
                if (nodesToRemove.contains(nodeIdToDelete)) {
                    deleteNodeFromRepository(nodeIdToDelete);
                }
            }

            nodes.removeIf(node -> nodesToRemove.contains(node.get(Constants.NODE_IDS).toString()));
            links.removeAll(linksToRemove);

            pipeline.setNodes(nodes);
            pipeline.setLinks(links);
            pipelineRepository.save(pipeline);
        }

        HashMap<String, String> response = new HashMap<>();
        response.put(Constants.MESSAGE, "Deleted Node Successfully");
        response.put(Constants.DESCRIPTION_FOR_INDEX, "The selected node and all its associated nodes and links have been successfully deleted.");
        return new ResponseDTO(true, response, null);
    }

    private void findForwardConnectedNodes(String nodeId, List<Map<String, Object>> allLinks, Set<String> nodesToRemove) {
        nodesToRemove.add(nodeId);
        for (Map<String, Object> link : allLinks) {
            String from = link.get(Constants.FROM).toString();
            String to = link.get(Constants.TO) != null ? link.get(Constants.TO).toString() : null;

            if (from.equals(nodeId) && to != null && !nodesToRemove.contains(to)) {
                findForwardConnectedNodes(to, allLinks, nodesToRemove);
            }
        }
    }

    private void deleteNodeFromRepository(String nodeId) {
        NodeConfigurationDataEntity nodeConfig = nodeConfigurationRepo.findByNodeId(nodeId).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(Constants.NODE_IS_NULL), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));

        ParsingEntity buckets = nodeConfig.getParsingEntity();
        ClassificationV2Entity classification = nodeConfig.getClassificationV2Entity();
        NormalizationEntity normalization = nodeConfig.getNormalizationEntity();
        WarehouseIndexSetEntity warehouseIndexSet = nodeConfig.getWarehouseIndexSetEntity();

        if (buckets != null) {
            parsingRepository.delete(buckets);
        } else if (classification != null) {
            classificationV2Repository.delete(classification);
        } else if (normalization != null) {
            normalizationRepository.delete(normalization);
        } else if (warehouseIndexSet != null) {
            warehouseIndexSetRepository.delete(warehouseIndexSet);
        }

        nodeConfigurationRepo.delete(nodeConfig);
    }



    /**
     * These method is mainly used to start the pipeline
     *
     * @param pipelineId
     * @return
     */
    @Override
    public ResponseDTO deployPipeline(String pipelineId) {
    	
    	CompletableFuture.runAsync(()->{
    		try {
    			PipelineEntity checkStatusOfPipeline = pipelineRepository.findByPipelineId(pipelineId);
    	        if (checkStatusOfPipeline.getPipelineStatus().equals(ConnectionStatusEnum.LIVE.getValue())) {
    	            return ;
    	        }

    	        if (!checkStatusOfPipeline.getPipelineStatus().equals(ConnectionStatusEnum.NOT_STARTED.getValue()) && !checkStatusOfPipeline.getPipelineStatus().equals(ConnectionStatusEnum.PAUSED.getValue())) {
    	            throw new CatsCustomException(new IllegalArgumentException("Pipeline status will be NotStarted OR Paused stage"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
    	        }

    	        PipelineEntity pipelineEntityInfo = pipelineRepository.findByPipelineId(pipelineId);
    	        if (pipelineEntityInfo == null) {
    	            throw new CatsCustomException(new IllegalArgumentException("Pipeline doesn't exist in pipeline stream info"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
    	        }


    	        // fetching all data , as per current design there won't be excessive data
    	        // in this collection which may cause issue while fetching complete data from collection


    	        List<CustomApplicationInfoEntity> customAppInfoList = customApplicationInfoRepository.findAll();
    	        Map<String, CustomApplicationInfoEntity> customApplicationMap = customAppInfoList.stream()
    	                .filter(app -> app.getRegisteredApplicationName() != null && !app.getRegisteredApplicationName().trim().isEmpty())
    	                .collect(Collectors.toMap(CustomApplicationInfoEntity::getRegisteredApplicationName, Function.identity()));

    	        // fetching all data of ConfigData collection,  for avoid multiple hit db collection
    	        // in this collection which may cause issue while fetching complete data from collection

    	        List<ConfigData> configDataList = configDataRepository.findAll();
    	        Map<String, ConfigData> configDataMap = configDataList.stream()
    	                .filter(data -> data.getType() != null && !data.getType().trim().isEmpty())
    	                .peek(dataMap -> {
    	                    if (dataMap.getProperties() == null) {
    	                        throw new CatsCustomException(new IllegalArgumentException("Elastic properties are missing"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
    	                    }
    	                }).collect(Collectors.toMap(ConfigData::getType, Function.identity()));

    	        // fetching all data of NodeConfigurationData  collection which related to given pipeline, and purpose of  avoid multiple times hit db collection
    	        // in this collection which may cause issue while fetching complete data from collection

    	        List<NodeConfigurationDataEntity> nodeConfigurationDataList = nodeConfigurationRepo.findAllByPipelineId(pipelineId);
    	        Map<String, NodeConfigurationDataEntity> nodeConfigMap = nodeConfigurationDataList.stream()
    	                .filter(nodeConfig -> nodeConfig.getNodeId() != null && !nodeConfig.getNodeId().trim().isEmpty())
    	                .collect(Collectors.toMap(NodeConfigurationDataEntity::getNodeId, Function.identity()));


    	        LinkedHashMap<String, String> nodesAndApplications = pipelineEntityInfo.getApplicationNames().stream().map(appName -> appName.split(": ", 2)).filter(parts -> parts.length == 2).collect(Collectors.toMap(parts -> parts[0].trim(), parts -> parts[1].trim(), (existing, replacement) -> existing, LinkedHashMap::new));

    	        LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String, Object>>> applicationPropertyTypeMap = new LinkedHashMap<>();
    	        ScdfParsePropertiesDTO scdfParsePropertiesDTO = new ScdfParsePropertiesDTO();
    	        for (Map.Entry<String, String> entry : nodesAndApplications.entrySet()) {
    	            String nodeId = entry.getKey();
    	            String applicationName = entry.getValue();

    	            CustomApplicationInfoEntity customAppInfo = customApplicationMap.get(applicationName);
    	            ConfigData configData = configDataMap.get(customAppInfo.getApplicationName());

    	            LinkedHashMap<String, Object> scdfApplicationProperties = (LinkedHashMap<String, Object>) configData.getProperties().get("application");
    	            LinkedHashMap<String, Object> scdfDeploymentProperties = (LinkedHashMap<String, Object>) configData.getProperties().get("deployment");

    	            //adding k8 specific properties for all node types
    	            scdfApplicationProperties.put("management.server.port","8080");
    	            scdfApplicationProperties.put("management.endpoints.web.base-path","/actuator");

    	            NodeConfigurationDataEntity nodeConfig = nodeConfigMap.get(nodeId);

    	            scdfParsePropertiesDTO.setApplicationProperties(scdfApplicationProperties);
    	            scdfParsePropertiesDTO.setProtocolName(customAppInfo.getApplicationName());
    	            scdfParsePropertiesDTO.setCurrentTopicName(nodeId);
    	            scdfParsePropertiesDTO.setConnectionId(pipelineEntityInfo.getConnectionId());
    	            scdfParsePropertiesDTO.setPipeLineId(pipelineId);
    	            String pipelineVersion=checkStatusOfPipeline.getVersion().concat("-").concat(checkStatusOfPipeline.getStage());
    	            String pipelineVersionEncoded = Base64.getEncoder().encodeToString(pipelineVersion.getBytes(StandardCharsets.UTF_8));
    	            scdfParsePropertiesDTO.setPipelineVersion(pipelineVersionEncoded);
    	            ApplicationNameEnum protocol = ApplicationNameEnum.fromName(customAppInfo.getApplicationName());

    	            switch (protocol) {
    	                case SOURCE_ELASTIC:
    	                    SourceConnectionEntity sourceConnection = nodeConfig.getSourceConnectionEntity();
    	                    scdfParsePropertiesDTO.setIndexName(sourceConnection.getIndexName());
    	                    handleSourceElasticProperties(scdfParsePropertiesDTO);
    	                    break;
    	                case SINK_ELASTIC:
    	                    //Changes as per warehouse multi support in pipeline
    	                    List<String> aliasNameList = nodeConfig.getWarehouseIndexSetEntity().getIndicesList().stream().map(e -> e.getAlias()).toList();
    	                    String aliasName = aliasNameList.size() == 1 ? aliasNameList.get(0) : String.join(",", aliasNameList);
    	                    scdfParsePropertiesDTO.setWarehouseIndexName(aliasName);
    	                    handleSinkElasticProperties(scdfParsePropertiesDTO);
    	                    break;
    	                case JSON_PROCESSOR:
    	                case PROCESSOR:
    	                    handleProcessorProperties(scdfParsePropertiesDTO);
    	                    scdfParsePropertiesDTO.getApplicationProperties().put("processor.groks", processBuckets(nodeConfig));
    	                    break;
                        case SCRIPT_PROCESSOR:
                            handleProcessorProperties(scdfParsePropertiesDTO);
                            scdfParsePropertiesDTO.getApplicationProperties().put("scriptConfig", processScript(nodeConfig));
                            break;
    	                case CLASSICFICATION:
    	                    handleProcessorProperties(scdfParsePropertiesDTO);

    	                    // hard coding will remove pose testing
                            scdfParsePropertiesDTO.getApplicationProperties().put("spring.data.elasticsearch.cluster-nodes", clusterNodes);
                            scdfParsePropertiesDTO.getApplicationProperties().put("spring.data.elasticsearch.cluster-name", clusterName);
                            scdfParsePropertiesDTO.getApplicationProperties().put("spring.elasticsearch.username", clusterUserName);
                            scdfParsePropertiesDTO.getApplicationProperties().put("spring.elasticsearch.password", clusterUserPassword);
    	                    scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.transformMessage-in-0.consumer.auto-offset-reset","earliest");
    	                    scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.topic1-out-0.destination-event-topic",eventTrackerTopic);
    	                    scdfParsePropertiesDTO.getApplicationProperties().put("spring.redis.sentinel.master", sentinelMaster);
    	                    scdfParsePropertiesDTO.getApplicationProperties().put("spring.redis.sentinel.nodes", sentinelNodes);
    	                    scdfParsePropertiesDTO.getApplicationProperties().put("rule.processing.rules",processClassification(nodeConfig));
                            scdfParsePropertiesDTO.getApplicationProperties().put("elasticsearch.auth.enabled",authEnabled);
                            scdfParsePropertiesDTO.getApplicationProperties().put("security.encryption.key",base64Key);

    	                    break;
    	                case DATA_MAPPER:
    	                    List<DataMapperEntity.SchemaInfo> dataMapper = nodeConfig.getDataMapperEntity().getSchemas();
    	                    handleProcessorProperties(scdfParsePropertiesDTO);
    	                    scdfParsePropertiesDTO.getApplicationProperties().put("isense.processor.mapper.config", processDataMapper(dataMapper));
    	                    break;
    	                case NORMALIZATION:
    	                    handleProcessorProperties(scdfParsePropertiesDTO);
    	                    scdfParsePropertiesDTO.getApplicationProperties().put("normalization.processor.json", processNormalization(nodeConfig));
    	                    break;
    	                default:
    	                    throw new IllegalArgumentException("Unsupported protocol: " + applicationName);
    	            }

    	            scdfParsePropertiesDTO.setPreviousTopicName(nodeId);

    	            LinkedHashMap<String, LinkedHashMap<String, Object>> innerMap = applicationPropertyTypeMap.computeIfAbsent(nodeId, k -> new LinkedHashMap<>());
    	            innerMap.put("application", scdfApplicationProperties);
    	            innerMap.put("deployment", scdfDeploymentProperties);
    	        }

    	        deployStreams(pipelineEntityInfo, applicationPropertyTypeMap);
    	        PipelineEntity existingPipeline = pipelineRepository.findByPipelineId(pipelineId);
    	        existingPipeline.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());
    	        pipelineRepository.save(existingPipeline);
    	        
    	        logger.info("Pipeline deployed successfully for pipelineId: {}", pipelineId);
			} catch (Exception e) {
				 logger.info("Pipeline deployed exception : {}", e);
			}
    	});

        return new ResponseDTO(true, "Pipeline Deployment in Progress ...", null);
    }
    
    
//    public ResponseDTO deployPipeline(String pipelineId) {
//
//        PipelineEntity checkStatusOfPipeline = pipelineRepository.findByPipelineId(pipelineId);
//        if (checkStatusOfPipeline.getPipelineStatus().equals(ConnectionStatusEnum.LIVE.getValue())) {
//            return new ResponseDTO(true, "Pipeline already in Live status", null);
//        }
//
//        if (!checkStatusOfPipeline.getPipelineStatus().equals(ConnectionStatusEnum.NOT_STARTED.getValue()) && !checkStatusOfPipeline.getPipelineStatus().equals(ConnectionStatusEnum.PAUSED.getValue())) {
//            throw new CatsCustomException(new IllegalArgumentException("Pipeline status will be NotStarted OR Paused stage"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
//        }
//
//        PipelineEntity pipelineEntityInfo = pipelineRepository.findByPipelineId(pipelineId);
//        if (pipelineEntityInfo == null) {
//            throw new CatsCustomException(new IllegalArgumentException("Pipeline doesn't exist in pipeline stream info"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
//        }
//
//
//        // fetching all data , as per current design there won't be excessive data
//        // in this collection which may cause issue while fetching complete data from collection
//
//
//        List<CustomApplicationInfoEntity> customAppInfoList = customApplicationInfoRepository.findAll();
//        Map<String, CustomApplicationInfoEntity> customApplicationMap = customAppInfoList.stream()
//                .filter(app -> app.getRegisteredApplicationName() != null && !app.getRegisteredApplicationName().trim().isEmpty())
//                .collect(Collectors.toMap(CustomApplicationInfoEntity::getRegisteredApplicationName, Function.identity()));
//
//        // fetching all data of ConfigData collection,  for avoid multiple hit db collection
//        // in this collection which may cause issue while fetching complete data from collection
//
//        List<ConfigData> configDataList = configDataRepository.findAll();
//        Map<String, ConfigData> configDataMap = configDataList.stream()
//                .filter(data -> data.getType() != null && !data.getType().trim().isEmpty())
//                .peek(dataMap -> {
//                    if (dataMap.getProperties() == null) {
//                        throw new CatsCustomException(new IllegalArgumentException("Elastic properties are missing"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
//                    }
//                }).collect(Collectors.toMap(ConfigData::getType, Function.identity()));
//
//        // fetching all data of NodeConfigurationData  collection which related to given pipeline, and purpose of  avoid multiple times hit db collection
//        // in this collection which may cause issue while fetching complete data from collection
//
//        List<NodeConfigurationDataEntity> nodeConfigurationDataList = nodeConfigurationRepo.findAllByPipelineId(pipelineId);
//        Map<String, NodeConfigurationDataEntity> nodeConfigMap = nodeConfigurationDataList.stream()
//                .filter(nodeConfig -> nodeConfig.getNodeId() != null && !nodeConfig.getNodeId().trim().isEmpty())
//                .collect(Collectors.toMap(NodeConfigurationDataEntity::getNodeId, Function.identity()));
//
//
//        LinkedHashMap<String, String> nodesAndApplications = pipelineEntityInfo.getApplicationNames().stream().map(appName -> appName.split(": ", 2)).filter(parts -> parts.length == 2).collect(Collectors.toMap(parts -> parts[0].trim(), parts -> parts[1].trim(), (existing, replacement) -> existing, LinkedHashMap::new));
//
//        LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String, Object>>> applicationPropertyTypeMap = new LinkedHashMap<>();
//        ScdfParsePropertiesDTO scdfParsePropertiesDTO = new ScdfParsePropertiesDTO();
//        for (Map.Entry<String, String> entry : nodesAndApplications.entrySet()) {
//            String nodeId = entry.getKey();
//            String applicationName = entry.getValue();
//
//            CustomApplicationInfoEntity customAppInfo = customApplicationMap.get(applicationName);
//            ConfigData configData = configDataMap.get(customAppInfo.getApplicationName());
//
//            LinkedHashMap<String, Object> scdfApplicationProperties = (LinkedHashMap<String, Object>) configData.getProperties().get("application");
//            LinkedHashMap<String, Object> scdfDeploymentProperties = (LinkedHashMap<String, Object>) configData.getProperties().get("deployment");
//
//            //adding k8 specific properties for all node types
//            scdfApplicationProperties.put("management.server.port","8080");
//            scdfApplicationProperties.put("management.endpoints.web.base-path","/actuator");
//
//            NodeConfigurationDataEntity nodeConfig = nodeConfigMap.get(nodeId);
//
//            scdfParsePropertiesDTO.setApplicationProperties(scdfApplicationProperties);
//            scdfParsePropertiesDTO.setProtocolName(customAppInfo.getApplicationName());
//            scdfParsePropertiesDTO.setCurrentTopicName(nodeId);
//            scdfParsePropertiesDTO.setConnectionId(pipelineEntityInfo.getConnectionId());
//            scdfParsePropertiesDTO.setPipeLineId(pipelineId);
//            String pipelineVersion=checkStatusOfPipeline.getVersion().concat("-").concat(checkStatusOfPipeline.getStage());
//            String pipelineVersionEncoded = Base64.getEncoder().encodeToString(pipelineVersion.getBytes(StandardCharsets.UTF_8));
//            scdfParsePropertiesDTO.setPipelineVersion(pipelineVersionEncoded);
//            ApplicationNameEnum protocol = ApplicationNameEnum.fromName(customAppInfo.getApplicationName());
//
//            switch (protocol) {
//                case SOURCE_ELASTIC:
//                    SourceConnectionEntity sourceConnection = nodeConfig.getSourceConnectionEntity();
//                    scdfParsePropertiesDTO.setIndexName(sourceConnection.getIndexName());
//                    handleSourceElasticProperties(scdfParsePropertiesDTO);
//                    break;
//                case SINK_ELASTIC:
//                    //Changes as per warehouse multi support in pipeline
//                    List<String> aliasNameList = nodeConfig.getWarehouseIndexSetEntity().getIndicesList().stream().map(e -> e.getAlias()).toList();
//                    String aliasName = aliasNameList.size() == 1 ? aliasNameList.get(0) : String.join(",", aliasNameList);
//                    scdfParsePropertiesDTO.setWarehouseIndexName(aliasName);
//                    handleSinkElasticProperties(scdfParsePropertiesDTO);
//                    break;
//                case JSON_PROCESSOR:
//                case PROCESSOR:
//                    handleProcessorProperties(scdfParsePropertiesDTO);
//                    scdfParsePropertiesDTO.getApplicationProperties().put("processor.groks", processBuckets(nodeConfig));
//                    break;
//                case CLASSICFICATION:
//                    handleProcessorProperties(scdfParsePropertiesDTO);
//
//                    // hard coding will remove pose testing
//
//                    scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.transformMessage-in-0.consumer.auto-offset-reset","earliest");
//                    scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.topic1-out-0.destination-event-topic",eventTrackerTopic);
//                    scdfParsePropertiesDTO.getApplicationProperties().put("spring.redis.sentinel.master", sentinelMaster);
//                    scdfParsePropertiesDTO.getApplicationProperties().put("spring.redis.sentinel.nodes", sentinelNodes);
//                    scdfParsePropertiesDTO.getApplicationProperties().put("rule.processing.rules",processClassification(nodeConfig));
//
//                    break;
//                case DATA_MAPPER:
//                    List<DataMapperEntity.SchemaInfo> dataMapper = nodeConfig.getDataMapperEntity().getSchemas();
//                    handleProcessorProperties(scdfParsePropertiesDTO);
//                    scdfParsePropertiesDTO.getApplicationProperties().put("isense.processor.mapper.config", processDataMapper(dataMapper));
//                    break;
//                case NORMALIZATION:
//                    handleProcessorProperties(scdfParsePropertiesDTO);
//                    scdfParsePropertiesDTO.getApplicationProperties().put("normalization.processor.json", processNormalization(nodeConfig));
//                    break;
//                default:
//                    throw new IllegalArgumentException("Unsupported protocol: " + applicationName);
//            }
//
//            scdfParsePropertiesDTO.setPreviousTopicName(nodeId);
//
//            LinkedHashMap<String, LinkedHashMap<String, Object>> innerMap = applicationPropertyTypeMap.computeIfAbsent(nodeId, k -> new LinkedHashMap<>());
//            innerMap.put("application", scdfApplicationProperties);
//            innerMap.put("deployment", scdfDeploymentProperties);
//        }
//
//        deployStreams(pipelineEntityInfo, applicationPropertyTypeMap);
//        PipelineEntity existingPipeline = pipelineRepository.findByPipelineId(pipelineId);
//        existingPipeline.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());
//        pipelineRepository.save(existingPipeline);
//
//        HashMap<String, String> response = new HashMap<>();
//        response.put(Constants.MESSAGE_FOR_PIPELINE, "Stream deployed successfully.");
//        logger.info("Pipeline deployed successfully for pipelineId: {}", pipelineId);
//
//        return new ResponseDTO(true, "Pipeline Deployed Successfully", null);
//    }

    /**
     * These method is mainly to write the json fpr classification
     *
     * @param nodeConfig
     * @return
     */
    private String processClassification(NodeConfigurationDataEntity nodeConfig) {
    	Map<String,List<ProcessingRule>> processingRules = prepareProcessingRule(nodeConfig.getClassificationV2Entity());
        try {
            String jsonString = objectMapper.writeValueAsString(processingRules);
            String base64Encoded = Base64.getEncoder().encodeToString(jsonString.getBytes(StandardCharsets.UTF_8));
            return base64Encoded;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize ProcessingRule", e);
        }

    }

    /**
     * These method is mainly to write the json fpr Data Mapper
     */
    private String processDataMapper(List<DataMapperEntity.SchemaInfo> schemas) {

        List<HashMap<String, Object>> schemaList = new ArrayList<>();
        schemas.stream().filter(schema -> schema != null).forEach(schema -> {
            HashMap<String, Object> mapperDataConfig = new HashMap<>();
            mapperDataConfig.put("schemaName", schema.getSchemaName());

            Map<String, String> header = schema.getDataMappingInfo().stream().filter(headerInfo -> headerInfo.getDataTransformation() == null)
                    .collect(Collectors.toMap(
                            headerInfo -> headerInfo.getDestinationHeaders().get(0).getDestinationName(),
                            headerInfo -> headerInfo.getSourceHeaders().get(0).getSourceName()
                    ));
            mapperDataConfig.put("oneToOneMapping", header);


            List<String> scriptList = schema.getDataMappingInfo().stream().filter(headerInfo -> headerInfo.getDataTransformation() != null)
                    .filter(headerInfo -> "SPLIT".equalsIgnoreCase(headerInfo.getDataTransformation().getTransformationOperation().getOperationType()) || "MERGE".equalsIgnoreCase(headerInfo.getDataTransformation().getTransformationOperation().getOperationType()))
                    .map(headerInfo -> headerInfo.getDataTransformation().getScriptKey())
                    .toList();
            HashMap derivedMapping = new HashMap();
            derivedMapping.put("js", scriptList);
            mapperDataConfig.put("derivedMapping", derivedMapping);

            if (!schema.getMapperName().isBlank()) {
                Optional<SchemaDetailsMaster> schemaDetailsMaster = schemaDetailsMasterRepository.findBySchemaName(schema.getSchemaName());
                Map<String, Object> lookUpMapping = schemaDetailsMaster.get().getMappingList().stream().filter(mappingEntry -> mappingEntry.getMapperName().equalsIgnoreCase(schema.getMapperName())).toList()
                        .stream().findFirst().get().getHeaderMappingList().stream().filter(mappingHeader -> mappingHeader.getTransformationType().equalsIgnoreCase("lookup"))
                        .collect(Collectors.toMap(mappingHeader -> mappingHeader.getDestinationColumnName(), mappingHeader -> mappingHeader.getLookupData()));
                mapperDataConfig.put("lookUpMapping", lookUpMapping);
            }

            mapperDataConfig.put("orderOfExecution", Arrays.asList("ONE_TO_ONE", "LOOK_UP", "DERIVED"));
            schemaList.add(mapperDataConfig);
        });

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(schemaList).replace("\"", "\\\"");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize Data_Mapper data", e);
        }

    }


    /**
     * These method is mainly to verify the appication name
     *
     * @param applicationName
     * @return
     */
    private CustomApplicationInfoEntity validateCustomAppInfo(String applicationName) {
        CustomApplicationInfoEntity customAppInfo = customApplicationInfoRepository.findByRegisteredApplicationName(applicationName);
        if (customAppInfo == null) {
            throw new CatsCustomException(new IllegalArgumentException("Application is not registered in custom application info"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }
        return customAppInfo;
    }

    /**
     * These method is mainly to check which type of service it's
     *
     * @param customAppInfo
     * @return
     */
    private ConfigData validateConfigData(CustomApplicationInfoEntity customAppInfo) {
        ConfigData configData = configDataRepository.findByType(customAppInfo.getApplicationName());
        if (configData == null) {
            throw new CatsCustomException(new IllegalArgumentException("Configuration data is missing"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }
        return configData;
    }

    /**
     * These method is mainly to extract the properties from config data
     *
     * @param configData
     * @return
     */
    private LinkedHashMap<String, Object> extractElasticPropertiesOfApplication(ConfigData configData) {
        HashMap<String, Object> properties = (HashMap<String, Object>) configData.getProperties();
        if (properties == null || properties.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("Elastic properties are missing"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }
        LinkedHashMap<String, Object> elasticApplicationProperties = (LinkedHashMap<String, Object>) properties.get("application");
        return elasticApplicationProperties;
    }

    /**
     * These method is mainly to extract the properties from config data
     *
     * @param configData
     * @return
     */
    private LinkedHashMap<String, Object> extractElasticPropertiesOfDeployment(ConfigData configData) {
        LinkedHashMap<String, Object> properties = (LinkedHashMap<String, Object>) configData.getProperties();
        if (properties == null || properties.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("Elastic properties are missing"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }
        LinkedHashMap<String, Object> deploymentProperties = (LinkedHashMap<String, Object>) properties.get("deployment");
        return deploymentProperties;
    }


    /**
     * These method is used for normalization
     *
     * @param nodeConfig
     * @return
     */
    private String processNormalization(NodeConfigurationDataEntity nodeConfig) {
        List<NormalizationEntity.HeaderMappings> headerMappings = nodeConfig.getNormalizationEntity().getHeaderMappings();
        List<NormalizationMasterDTO> normalizationDTOs = new ArrayList<>();
        for (NormalizationEntity.HeaderMappings headerMapping : headerMappings) {
            Map<Object, Object> mapData = new HashMap<>();
            NormalizationMasterDTO normalizationDTO = new NormalizationMasterDTO();
            normalizationDTO.setCustomHeaderName(headerMapping.getHeaderName());
            normalizationDTO.setNormalizationLogic(headerMapping.getNormalizationLogicType());
            normalizationDTO.setSelectedHeaderName(headerMapping.getMappedHeaderName());
            normalizationDTO.setCustomHeaderDatatype(headerMapping.getDataType());
            normalizationDTO.setConverterType(headerMapping.getDataType());

            if (headerMapping.getDataValue() != null) {
                normalizationDTO.setCurrencyOrAccountingSymbol(headerMapping.getDataValue());
                normalizationDTO.setDateTimeFormat(headerMapping.getLocalValue());
                normalizationDTO.setDecimalPlaces(Integer.parseInt(headerMapping.getDecimalPlace()));
            }

            if (headerMapping.getLookupSetting() != null && !headerMapping.getLookupSetting().isEmpty()) {
                mapData = headerMapping.getLookupSetting().stream()
                        .collect(Collectors.toMap(
                                lookupSetting -> lookupSetting.getLookupValue(),
                                lookupSetting -> {
                                    String lookupDefault = lookupSetting.getDefaultValue();
                                    return (lookupDefault != null && !lookupDefault.isEmpty()) ? lookupDefault : "";
                                }
                        ));

                normalizationDTO.setLookUpMap(mapData);
            }
            normalizationDTOs.add(normalizationDTO);
        }

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(normalizationDTOs).replace("\"", "\\\"");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize normalization data", e);
        }
    }

    /**
     * These method is use for grok processor
     *
     * @param nodeConfig
     * @return
     */
    private String processBuckets(NodeConfigurationDataEntity nodeConfig) {
        Optional<ParsingEntity> optionalBucket = parsingRepository.findById(nodeConfig.getParsingEntity().getId());
        if (optionalBucket.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("Bucket doesn't exist"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }

        ParsingEntity bucket = optionalBucket.get();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(bucket);
            String base64Encoded = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
            return base64Encoded;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize updated parsing grok Object for core service properties input data", e);
        }
    }

    /**
     *  This method use for script processor 
     * @param nodeConfig
     * @return
     */
    private String processScript(NodeConfigurationDataEntity nodeConfig) {
    	ScriptParsingConfigDTO parsingConfig=new ScriptParsingConfigDTO();
    	DataScriptEntity dataScript = nodeConfig.getDataScriptEntity();
    	String language = dataScript.getLanguage();
    	String script = dataScript.getScript();

        String base64Script = Base64.getEncoder().encodeToString(script.getBytes(StandardCharsets.UTF_8));
        parsingConfig.setScriptLanguage(language);
        parsingConfig.setScript(base64Script);
        //return objectMapper.writeValueAsString(parsingConfig);
        try {
           String json = objectMapper.writeValueAsString(parsingConfig);
           return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

       // return encodedMessage;
    }

    /**
     * These Methos is mainly for deploy these stream
     *
     * @param pipelineEntityInfo
     * @param applicationPropertyTypeMap
     */
    public void deployStreams(PipelineEntity pipelineEntityInfo, LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String, Object>>> applicationPropertyTypeMap) {
        List<String> applicationNames = pipelineEntityInfo.getApplicationNames();
        LinkedHashMap<String, String> finalProperties = new LinkedHashMap<>();
        for (String appName : applicationNames) {
            String applicationNode = appName.split(": ")[0];
            LinkedHashMap<String, LinkedHashMap<String, Object>> appProperties = applicationPropertyTypeMap.get(applicationNode);

            if (appProperties.containsKey("application")) {
                appProperties.get("application").forEach((key, value) -> {
                    finalProperties.put("app." + applicationNode + "." + key, String.valueOf(value));
                });
            }
            if (appProperties.containsKey("deployment")) {
                appProperties.get("deployment").forEach((key, value) -> {
                   finalProperties.put("deployer." + applicationNode + "." + key, String.valueOf(value));
                });
            }
        }

        logger.info("Attempting to deploy stream: " + pipelineEntityInfo.getStreamName());
        try {
            scdfIntegrationService.deployStream(pipelineEntityInfo.getPipelineId(), finalProperties);
        } catch (Exception e) {
        	pipelineEntityInfo.setPipelineStatus(ConnectionStatusEnum.ERROR.getValue());
        	pipelineRepository.save(pipelineEntityInfo);
//            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "core.srv.issue");
        }
        logger.info("Stream deployed successfully: " + pipelineEntityInfo.getStreamName());
        pipelineEntityInfo.setDeploy(true);
        pipelineRepository.save(pipelineEntityInfo);
    }

    private void handleSourceElasticProperties(ScdfParsePropertiesDTO scdfParsePropertiesDTO) {
        handleSourceAndSinkElasticProperties(scdfParsePropertiesDTO);
        scdfParsePropertiesDTO.getApplicationProperties().put("elastic.destination.indexname", scdfParsePropertiesDTO.getIndexName());
        scdfParsePropertiesDTO.getApplicationProperties().put("elastic.destination.startTimestamp", scdfParsePropertiesDTO.getPauseTimeInMillis());
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.addMessageToSource-out-0.destination", scdfParsePropertiesDTO.getCurrentTopicName());
        scdfParsePropertiesDTO.getApplicationProperties().put("pipeline.version.name", scdfParsePropertiesDTO.getPipelineVersion());
        scdfParsePropertiesDTO.getApplicationProperties().put("stream.id", scdfParsePropertiesDTO.getPipeLineId());
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.redis.sentinel.master", sentinelMaster);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.redis.sentinel.nodes", sentinelNodes);

    }

    private void handleSinkElasticProperties(ScdfParsePropertiesDTO scdfParsePropertiesDTO) {
        handleSourceAndSinkElasticProperties(scdfParsePropertiesDTO);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.messageSaved-in-0.group", UUID.randomUUID().toString());
        scdfParsePropertiesDTO.getApplicationProperties().put("elastic.destination.indexname", scdfParsePropertiesDTO.getWarehouseIndexName());
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.messageSaved-in-0.destination", scdfParsePropertiesDTO.getPreviousTopicName());
        scdfParsePropertiesDTO.getApplicationProperties().put("elastic.destination.isgenerate_logid", false);
        scdfParsePropertiesDTO.getApplicationProperties().put("elastic.destination.ismulti.warehouse", true);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.redis.sentinel.master", sentinelMaster);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.redis.sentinel.nodes", sentinelNodes);

    }

    private void handleSourceAndSinkElasticProperties(ScdfParsePropertiesDTO scdfParsePropertiesDTO) {
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.data.elasticsearch.cluster-nodes", clusterNodes);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.data.elasticsearch.cluster-name", clusterName);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.elasticsearch.username", clusterUserName);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.elasticsearch.password", clusterUserPassword);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.kafka.binder.brokers", scdfKafkaIP);
        scdfParsePropertiesDTO.getApplicationProperties().put("elasticsearch.auth.enabled",authEnabled);
        scdfParsePropertiesDTO.getApplicationProperties().put("security.encryption.key",base64Key);
    }

    private void handleProcessorProperties(ScdfParsePropertiesDTO scdfParsePropertiesDTO) {
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.kafka.binder.brokers", scdfKafkaIP);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.transformMessage-in-0.destination", scdfParsePropertiesDTO.getPreviousTopicName());
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.transformMessage-out-0.destination", scdfParsePropertiesDTO.getCurrentTopicName());
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.transformMessage-in-0.group", UUID.randomUUID().toString());
        scdfParsePropertiesDTO.getApplicationProperties().put("service.node.id", scdfParsePropertiesDTO.getCurrentTopicName());
        scdfParsePropertiesDTO.getApplicationProperties().put("pipeline.name", scdfParsePropertiesDTO.getPipeLineId());
        scdfParsePropertiesDTO.getApplicationProperties().put("fail.message.kafka.topic", scdfParsePropertiesDTO.getApplicationProperties().get("fail.message.kafka.topic"));

    }



    private String saveClonedPipeline(PipelineDTO pipelineDTO, String pipelineStatus) {
        PipelineEntity pipelineEntity = new PipelineEntity();
        BeanUtils.copyProperties(pipelineDTO, pipelineEntity);

        SourceConnector connector = sourceConnectorRepo.findByConnectionID(pipelineDTO.getConnectionId());
        if (connector == null)
            throw new CatsCustomException(new IllegalArgumentException(Constants.WRONG_CONNECTION_ID), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "error.fetching.source.connector");
        String newPipelineId = genratePipelineId(connector.getConnectionName());
        String indexName = savePipelineNodes(pipelineDTO.getNodes(), newPipelineId, pipelineDTO.getLinks());
        pipelineEntity.setPipelineId(newPipelineId);
        pipelineEntity.setConnectionId(pipelineDTO.getConnectionId());
        pipelineEntity.setIndexName(indexName);
        pipelineEntity.setPipelineStatus(pipelineStatus);
        pipelineEntity.setReferenceId(pipelineDTO.getPipelineId());
        pipelineEntity.setCreatedDate(System.currentTimeMillis());
        pipelineEntity.setUpdatedDate(System.currentTimeMillis());
        pipelineRepository.save(pipelineEntity);
        return newPipelineId;
    }

    private String savePipelineNodes(List<Map<String, Object>> allNodesDetails, String pipelineId, List<Map<String, Object>> links) {
        String indexName = "";
        for (Map<String, Object> nodeDetails : allNodesDetails) {

            String nodeType = (String) nodeDetails.get(Constants.TYPE);
            String nodeId = (String) nodeDetails.get(Constants.NODE_IDS);
            Optional<NodeConfigurationDataEntity> nodeExistence = nodeConfigurationRepo.findByNodeId(nodeId);
            if (nodeExistence.isPresent())
                throw new CatsCustomException(new IllegalArgumentException("Expected new node id found existing one"), HttpStatus.BAD_REQUEST.toString(), "node.allready.exist");
            String oldnodeId = (String) nodeDetails.get(Constants.OLD_NODE_ID);
            NodeConfigurationDataEntity oldnNodeConfiguration = nodeConfigurationRepo.findByNodeId(oldnodeId).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException("Node is not present in node configuration"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist"));
            NodeConfigurationDataEntity nodeConfiguration = new NodeConfigurationDataEntity();
            nodeConfiguration.setPipelineId(pipelineId);
            nodeConfiguration.setAction(oldnNodeConfiguration.getAction());
            nodeConfiguration.setNodeId(nodeId);
            if (nodeType.equalsIgnoreCase(NodeTypeEnum.ALL_SOURCE.getValue())) {
                SourceConnectionEntity newSource = new SourceConnectionEntity();
                SourceConnectionEntity oldSource = oldnNodeConfiguration.getSourceConnectionEntity();
                BeanUtils.copyProperties(oldSource, newSource);
                newSource.setId(new ObjectId().toString());
                newSource = sourceConnectorRepository.save(newSource);
                nodeConfiguration.setSourceConnectionEntity(newSource);
                indexName = oldnNodeConfiguration.getSourceConnectionEntity().getIndexName();

            } else if (nodeType.equalsIgnoreCase(NodeTypeEnum.PROCESSOR.getValue())) {
                ParsingEntity newBucket = new ParsingEntity();
                String previousNodeId = getPreviousNodeId(nodeId, links);
                ParsingEntity oldBuckets = oldnNodeConfiguration.getParsingEntity();
                BeanUtils.copyProperties(oldBuckets, newBucket);
                newBucket.setPipelineId(pipelineId);
                newBucket.setNodeId(nodeId);
                newBucket.setPreviousNodeId(previousNodeId);
                newBucket.setId(new ObjectId().toString());
                newBucket = parsingRepository.save(newBucket);
                nodeConfiguration.setParsingEntity(newBucket);
                nodeConfiguration.setPreviousNodeId(previousNodeId);
                nodeConfiguration.setSampleIndexName(oldnNodeConfiguration.getSampleIndexName());


            } else if (nodeType.equalsIgnoreCase(NodeTypeEnum.NORMALIZATION.getValue())) {
                NormalizationEntity newNormalization = new NormalizationEntity();
                NormalizationEntity oldNormalization = oldnNodeConfiguration.getNormalizationEntity();
                BeanUtils.copyProperties(oldNormalization, newNormalization);
                newNormalization.setId(new ObjectId().toString());
                newNormalization = normalizationRepository.save(newNormalization);
                nodeConfiguration.setNormalizationEntity(newNormalization);
                String previousNodeId = getPreviousNodeId(nodeId, links);
                nodeConfiguration.setPreviousNodeId(previousNodeId);
                nodeConfiguration.setSampleIndexName(oldnNodeConfiguration.getSampleIndexName());

            } else if (nodeType.equalsIgnoreCase(NodeTypeEnum.CLASSICFICATION.getValue())) {
//                ClassificationEntity newClassification = new ClassificationEntity();
            	ClassificationV2Entity newClassification = new ClassificationV2Entity();
//                ClassificationEntity oldClassification = oldnNodeConfiguration.getClassificationEntity();
                ClassificationV2Entity oldClassification = oldnNodeConfiguration.getClassificationV2Entity();
                BeanUtils.copyProperties(oldClassification, newClassification);
                newClassification.setId(new ObjectId().toString());
//                newClassification = classificationRepository.save(newClassification);
                newClassification = classificationV2Repository.save(newClassification);
//                nodeConfiguration.setClassification(newClassification);
                nodeConfiguration.setClassificationV2Entity(newClassification);

                String previousNodeId = getPreviousNodeId(nodeId, links);
                nodeConfiguration.setPreviousNodeId(previousNodeId);
                nodeConfiguration.setSampleIndexName(oldnNodeConfiguration.getSampleIndexName());

            } else if (nodeType.equals(NodeTypeEnum.WAREHOUSE.getValue())) {
                WarehouseIndexSetEntity newWarehouseIndexSet = new WarehouseIndexSetEntity();
                WarehouseIndexSetEntity oldWarehouseIndexSet = oldnNodeConfiguration.getWarehouseIndexSetEntity();
                BeanUtils.copyProperties(oldWarehouseIndexSet, newWarehouseIndexSet);
                newWarehouseIndexSet.setId(new ObjectId().toString());
                newWarehouseIndexSet.setPipelineId(pipelineId);
                newWarehouseIndexSet = warehouseIndexSetRepository.save(newWarehouseIndexSet);
                nodeConfiguration.setWarehouseIndexSetEntity(newWarehouseIndexSet);
                String previousNodeId = getPreviousNodeId(nodeId, links);
                nodeConfiguration.setPreviousNodeId(previousNodeId);

            } else if (nodeType.equals(NodeTypeEnum.DATA_MAPPER.getValue())) {
                DataMapperEntity newDataMapper = new DataMapperEntity();
                String previousNodeId = getPreviousNodeId(nodeId, links);
                DataMapperEntity oldDataMapper = oldnNodeConfiguration.getDataMapperEntity();
                BeanUtils.copyProperties(oldDataMapper, newDataMapper);
                newDataMapper.setId(new ObjectId().toString());
                newDataMapper.setPipelineId(pipelineId);
                newDataMapper.setNodeId(nodeId);
                newDataMapper.setPreviousNodeId(previousNodeId);
                newDataMapper = dataMapperRepository.save(newDataMapper);
                nodeConfiguration.setDataMapperEntity(newDataMapper);
                nodeConfiguration.setPreviousNodeId(previousNodeId);
                nodeConfiguration.setSampleIndexName(oldnNodeConfiguration.getSampleIndexName());

            }

            nodeConfigurationRepo.save(nodeConfiguration);


        }


        return indexName;
    }


    /*
     * get all data source overview using pipelineID
     */
    @Override
    public ResponseDTO getDataSourceConfigOverview(String pipelineId) {

        PipelineEntity pipeline = pipelineRepository.findByPipelineId(pipelineId);
        if (pipeline == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_NOT_FOUND), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
        }

        List<Map<String, Object>> nodes = pipeline.getNodes();
        Optional<Map<String, Object>> dataSource = nodes.stream()
                .filter(map -> map.containsValue(Constants.SOURCE_NODE))
                .map(map -> (Map<String, Object>) ((Map<String, Object>) map.get(Constants.CUSTOM_NODE_PROPERTIES)).get(Constants.PROPERTY))
                .findFirst();

        return new ResponseDTO(true, dataSource.isPresent()?dataSource.get():Map.of(), null);
    }

    /*
     * Get overview of parsing node using nodeId and pipeline Id
     */
    @Override
    public ResponseDTO getDataParsingOverview(PipelineOverviewDTO overviewDTO) {
        return new ResponseDTO(true, "As per changes in wireframe of parser node we can't overview parsing node data until overview wireframe change accordig to parser", null);


    }




    /*
     * Get overview of warehouse using pipeline id
     */
    @Override
    public ResponseDTO getWarehouseOverview(String pipelineId) {
        PipelineEntity pipeline = pipelineRepository.findByPipelineId(pipelineId);
        if (pipeline == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_NOT_FOUND), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
        }

        List<Map<String, Object>> nodes = pipeline.getNodes();
        Optional<Map<String, Object>> dataSource = nodes.stream()
                .filter(map -> map.containsValue(Constants.DESTINATION))
                .map(map -> (Map<String, Object>) ((Map<String, Object>) map.get(Constants.CUSTOM_NODE_PROPERTIES)).get(Constants.SELECTED_ITEM_INFO))
                .findFirst();


        return new ResponseDTO(true, dataSource.isPresent()?dataSource.get():Map.of(), null);
    }


    /**
     * This method made to fetch all the Stages drop-down
     *
     * @return ResponseDTO
     */

    @Override
    public ResponseDTO getStages() {
        List<DropDownDataResponseDTO> response = new ArrayList<>();
        for (StageEnum stage : StageEnum.values()) {
            DropDownDataResponseDTO responseHelper = new DropDownDataResponseDTO();
            responseHelper.setName(stage.getValue());
            responseHelper.setId(UUID.randomUUID().toString());
            response.add(responseHelper);
        }
        return new ResponseDTO(true, response, null);
    }

    /**
     * This method made to fetch all the Standards drop-down
     *
     * @return ResponseDTO
     */

    @Override
    public ResponseDTO getStandards() {
        List<DropDownDataResponseDTO> response = new ArrayList<>();
        for (StandardEnum standard : StandardEnum.values()) {
            DropDownDataResponseDTO responseHelper = new DropDownDataResponseDTO();
            responseHelper.setName(standard.getValue());
            responseHelper.setId(UUID.randomUUID().toString());
            response.add(responseHelper);
        }
        return new ResponseDTO(true, response, null);
    }

    /**
     * These method is mainly use to change the current status
     *
     * @param groupId
     * @return
     */
    public String currentPipeline(String groupId) {

        List<PipelineEntity> allPipelines = pipelineRepository.findAllByGroupId(groupId)
                .stream()
                .peek(p -> p.setCurrentTag(false))
                .toList();

        pipelineRepository.saveAll(allPipelines);

        //2.Filter parent pipelines (referenceId == null or empty)
        List<PipelineEntity> parentPipelines = allPipelines.stream().filter(p -> p.getReferenceId() == null || p.getReferenceId().isEmpty()).toList();
        if (parentPipelines.size() > 1) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.MULTIPLE_PIPELINE_EXIST), HttpStatus.BAD_REQUEST.toString(), "mutliple.pipelines");
        }
        // 3. pipeline with Stage = live and Status = live
        List<PipelineEntity> liveLivePipeline = parentPipelines.stream().filter(p -> ConnectionStatusEnum.LIVE.getValue().equalsIgnoreCase(p.getStage()) && p.getPipelineStatus() != null && ConnectionStatusEnum.LIVE.getValue().equalsIgnoreCase(p.getPipelineStatus())).toList();

        if (!liveLivePipeline.isEmpty()) {
            liveLivePipeline.stream().map(pipeline -> {
                pipeline.setCurrentTag(true);
                pipelineRepository.save(pipeline);
                return pipeline.getPipelineId();
            });
        }

        //4. multiple pipeline with Stage = live and Status = live so it will get the latest one with updatedDate
        Optional<PipelineEntity> latestlivePipeline = allPipelines.stream().filter(p -> ConnectionStatusEnum.LIVE.getValue().equalsIgnoreCase(p.getStage()) && p.getPipelineStatus() != null && ConnectionStatusEnum.LIVE.getValue().equalsIgnoreCase(p.getPipelineStatus())).max(Comparator.comparingLong(PipelineEntity::getUpdatedDate));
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


    /*8
    These method is mainly use to get the dropdown list
     */
    @Override
    public ResponseDTO getVersionDropDown(String groupId) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdDate");
        List<PipelineEntity> pipelines = pipelineRepository.findAllByGroupIds(groupId, sort);
        if (pipelines.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_CANNOT_BE_NULL), HttpStatus.NOT_FOUND.toString(), "object.not.null");
        }
        List<VersionDropDownDTO> versionList = pipelines.stream().map(data -> {
            VersionDropDownDTO versionDropDownDTO = new VersionDropDownDTO();
            versionDropDownDTO.setVersionAndStage(data.getVersionAndStage());
            versionDropDownDTO.setUpdatedBy(data.getUpdatedBy());
            versionDropDownDTO.setCreatedOn(LocatDateAndTimeUtils.localDateAndTime_7(data.getCreatedDate()));
            versionDropDownDTO.setLastUpdated(LocatDateAndTimeUtils.localDateAndTime_7(data.getUpdatedDate()));
            versionDropDownDTO.setCurrent(data.isCurrentTag());
            versionDropDownDTO.setStatus(data.getPipelineStatus());
            versionDropDownDTO.setGroupId(data.getGroupId());
            versionDropDownDTO.setPipelineId(data.getPipelineId());
            return versionDropDownDTO;
        }).toList();
        Map<String, Object> result = new HashMap<>();
        result.put("version", versionList);
        return new ResponseDTO(true, result, null);
    }


    public String createVersion(String version, String standard) {
        String[] verArr = version.split("\\.");
        Integer major = Integer.valueOf(verArr[0]);
        Integer minor = Integer.valueOf(verArr[1]);
        Integer patch = Integer.valueOf(verArr[2]);

        if (standard.equals(StandardEnum.MAJOR.getValue())) {
            major++;
        } else if (standard.equals(StandardEnum.MINOR.getValue())) {
            minor++;
        } else if (standard.equals(StandardEnum.PATCH.getValue())) {
            patch++;
        }
        StringBuilder builder = new StringBuilder();
        builder.append(major).append(".").append(minor).append(".").append(patch);
        return builder.toString();
    }

    /**
     * This method made to delete node of pipeline.
     *
     * @param pipelineId
     * @param nodeId
     * @return ResponseDTO
     */

    @Override
    public ResponseDTO deletePipelineNode(String pipelineId, String nodeId) {
        PipelineEntity pipelineEntity = pipelineRepository.findByPipelineId(pipelineId);
        if (pipelineEntity == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_NOT_FOUND),
                    HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }

        int index = 0;
        String previousNodeId = null;
        String nextNodeId = null;
        Map<String, Object> deletedNode = null;
        List<Map<String, Object>> nodes = pipelineEntity.getNodes();

        for (Map<String, Object> node : nodes) {
            if (((String) node.get(Constants.NODE_IDS)).equalsIgnoreCase(nodeId)) {
                if (nodes.size() == 1) {
                    nodeConfigurationRepo.delete(nodeConfigurationRepo.findByNodeId(nodeId).get());

                    deletedNode = node;
                } else {
                    Optional<NodeConfigurationDataEntity> nodeConfigOptionalObj = nodeConfigurationRepo.findByNodeId(nodeId);
                    if (nodeConfigOptionalObj.isEmpty()) {
                        throw new CatsCustomException(new IllegalArgumentException(Constants.NODE_NOT_FOUND),
                                HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
                    }
                    previousNodeId = nodeConfigOptionalObj.get().getPreviousNodeId();

                    if (previousNodeId != null) {
                        if (nodes.size() > index + 1) {
                            Map<String, Object> nextNode = nodes.get(index + 1);
                            nextNodeId = (String) nextNode.get(Constants.NODE_IDS);
                            Optional<NodeConfigurationDataEntity> nextNodeConfigOptionalObj = nodeConfigurationRepo.findByNodeId(nextNodeId);
                            nextNodeConfigOptionalObj.get().setPreviousNodeId(previousNodeId);
                            nodeConfigurationRepo.save(nextNodeConfigOptionalObj.get());
                        }

                    }
                    nodeConfigurationRepo.delete(nodeConfigOptionalObj.get());
                    deletedNode = node;
                }
            }
            index++;
        }
        nodes.remove(deletedNode);
        pipelineEntity.setNodes(nodes);
        pipelineRepository.save(pipelineEntity);

        List<Map<String, Object>> links = pipelineEntity.getLinks();
        Map<String, Object> markForRemovalLink = null;
        Map<String, Object> markForUpdationLink = null;

        for (Map<String, Object> link : links) {
            if (((String) link.get(Constants.TO)).equalsIgnoreCase(nodeId)) {
                link.put(Constants.TO, nextNodeId);
                String toHandlerIdOfPreviousNode = (String) link.get(Constants.TO_HANDLER_ID);
                String toHandlerPrefix = toHandlerIdOfPreviousNode.substring(0, (toHandlerIdOfPreviousNode.length() - nodeId.length()));
                link.put(Constants.TO_HANDLER_ID, toHandlerPrefix + nextNodeId);
                markForUpdationLink = link;
            }
            if (((String) link.get(Constants.FROM)).equalsIgnoreCase(nodeId)) {
                markForRemovalLink = link;
            }

        }
        if (markForRemovalLink != null)
            links.remove(markForRemovalLink);

        if (markForUpdationLink != null) {
            links.remove(markForUpdationLink);
            if (((String) markForUpdationLink.get(Constants.TO)) != null)
                links.add(markForUpdationLink);
        }


        pipelineEntity.setLinks(links);
        ;
        pipelineRepository.save(pipelineEntity);

        return new ResponseDTO(true, "Node Deleted Successfully", null);
    }

    private String getPreviousNodeId(String currentNodeId, List<Map<String, Object>> links) {
        return links.stream()
                .filter(link -> currentNodeId.equals(String.valueOf(link.get(Constants.TO))))
                .map(link -> String.valueOf(link.get(Constants.FROM)))
                .findFirst()
                .orElse(null);
    }


    /**
     * This API is used to pause the pipeline.
     *
     * @param pipelineId the ID of the pipeline to stop
     * @return a ResponseDTO indicating the operation result
     */
    @Override
    public ResponseDTO stopCustomPipeline(String pipelineId) {

        PipelineEntity pipelineEntityInfo = pipelineRepository.findByPipelineId(pipelineId);
        if (pipelineEntityInfo == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_CANNOT_BE_NULL), HttpStatus.NOT_FOUND.toString(), "object.not.null");
        }

        long pauseTime = System.currentTimeMillis();

        try {
            scdfIntegrationService.unDeployStream(pipelineId);
        } catch (Exception e) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.SCDF_EXCEPTION), HttpStatus.NOT_FOUND.toString(), "object.not.null");
        }
        logger.info("Stream undeployed successfully: {}", pipelineId);

        pipelineEntityInfo.setDeploy(false);
        pipelineEntityInfo.setLastPauseTime(pauseTime);

        pipelineEntityInfo.setPipelineStatus(ConnectionStatusEnum.PAUSED.getValue());

        pipelineRepository.save(pipelineEntityInfo);

        HashMap<String, String> response = new HashMap<>();
        response.put(Constants.MESSAGE_FOR_PIPELINE, "Stream undeployed successfully.");
        logger.info("Pipeline stopped successfully for pipelineId: {}", pipelineId);

        return new ResponseDTO(true, response, null);
    }


    private String genratePipelineId(String connectionName) {
        String pipeLineNamePrefix = Constants.PIPELINE_PREF + connectionName.substring(0, 3) + "-";
        String newPipelineId = sequenceGenerator.generateId(Constants.ELASTIC_SEQUENCE, Constants.PIPELINE_ID, pipeLineNamePrefix, true);
        return newPipelineId;
    }


    public void deleteUnusedConfigNode(String pipelineId) {

        PipelineEntity pipelineNodes = pipelineRepository.findByPipelineId(pipelineId);
        if (pipelineNodes != null) {
            List<String> nodeIdsToDelete = nodeConfigurationRepo.findByPipelineId(pipelineId)
                    .stream()
                    .filter(nodes -> pipelineNodes.getNodes().stream().noneMatch(node -> node.get(Constants.NODE_IDS).equals(nodes.getNodeId())))
                    .map(NodeConfigurationDataEntity::getNodeId).toList();

            nodeConfigurationRepo.deleteByNodeIdIn(nodeIdsToDelete);
        }

    }

    @Override
    public ResponseDTO markIsAffectedFalse(String pipelineId) {
        PipelineEntity pipeline = pipelineRepository.findByPipelineId(pipelineId);
        if (pipeline == null)
            throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_CANNOT_BE_NULL), HttpStatus.NOT_FOUND.toString(), "object.not.null");
        pipeline.setAffected(false);
        pipelineRepository.save(pipeline);
        return new ResponseDTO(true, Constants.PIPELINE_MARK_UNAFFECTED, null);
    }

    private Map<String, List<ProcessingRule>> prepareProcessingRule(ClassificationV2Entity classificationV2Entity) {
        List<IserveCiDetailsMappingEntity> iServeMappingInfoList =iserveCiDetailsMappingRepository.findAll();
        List<Schema> selectedSchemas = classificationV2Entity.getSelectedSchemas();
        Map<String, List<ProcessingRule>> schemaToProcessingRules = new HashMap<>();
        for (Schema schema : selectedSchemas) {
            String schemaName = schema.getSchemaName();
            List<String> eventClassificationIds = schema.getSelectedEventClassification().stream()
                .map(event -> event.getEventClassificationId())
                .toList();
            List<EventClassificationEntity> eventClassifications = eventClassificationRepository
                    .findByEventClassificationIdIn(eventClassificationIds);

            List<ProcessingRule> processingRules = eventClassifications.stream().map(event -> {
                ProcessingRule processingRule = new ProcessingRule();
                processingRule.setEventClassificationID(event.getEventClassificationId());
                processingRule.setRuleId(event.getEventClassificationId() +"#"+ classificationV2Entity.getPipeleineId());
                processingRule.setOid(event.getId());

                if (event.getEventClearCondition().getLogic() != null && !event.getEventClearCondition().getLogic().isEmpty())
                    processingRule.setConditionType(event.getEventClearCondition().getLogic());

                processingRule.setOccurrenceCount(event.getEventClearCondition().getOccurence());
                processingRule.setQuery1(event.getBuilderMode().getQuery());
                processingRule.setQuery2(event.getEventClearCondition().getQuery());
                processingRule.setEventEntityHeaders(event.getBuilderMode().getEventEntityHeaders());
                if(!iServeMappingInfoList.isEmpty())
                {
                    IserveCiDetailsMappingEntity iserveCiDetails = iServeMappingInfoList.get(0); // fetching 0 as this master table will have only 1 entry
                    Map<String, Map<String, String>> ciDetailsBySchema = iserveCiDetails.getCiMappingDetails().get(schemaName);
                    processingRule.setIServeCiDetailsMapping(ciDetailsBySchema);
                }
                if (event.getEventClearCondition().getClearEventWaitTimeUnit() != null && !event.getEventClearCondition().getClearEventWaitTimeUnit().isEmpty()) {
                    long waitTime = event.getEventClearCondition().getClearEventWaitTime();
                    String clearEventWaitTimeUnit = event.getEventClearCondition().getClearEventWaitTimeUnit();
                    switch (clearEventWaitTimeUnit.toLowerCase()) {
                        case "minutes":
                            waitTime = waitTime * 60;
                            break;
                        case "hours":
                            waitTime = waitTime * 60 * 60;
                            break;
                    }
                    processingRule.setClearTimeInSeconds(waitTime);
                }

                HashMap<String, Object> query1Json = new HashMap<>();
                query1Json.put("isStatus", "Raised");

                HashMap<String, Object> query2Json = new HashMap<>();
                query2Json.put("isStatus", "Cleared");

                try {
                    processingRule.setQuery1Json(objectMapper.writeValueAsString(query1Json));
                    processingRule.setQuery2Json(objectMapper.writeValueAsString(query2Json));
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }

                processingRule.setExtraJson(event.getEventClassificationTagging());

                return processingRule;
            }).toList();

            schemaToProcessingRules.put(schemaName, processingRules);
        }

        return schemaToProcessingRules;
    }
    

}
