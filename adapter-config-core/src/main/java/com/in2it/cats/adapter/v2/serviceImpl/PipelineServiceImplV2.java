package com.in2it.cats.adapter.v2.serviceImpl;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DataPipelineResponseDTO;
import com.in2it.cats.adapter.dto.PipelineByIdDTO;
import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.dto.PipelineFilterDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.PipelineResponseDTO;
import com.in2it.cats.adapter.dto.PipelineStatusDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.enums.ExceptionMessageEnum;
import com.in2it.cats.adapter.enums.StageEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.v2.creational.PipelineBuilder;
import com.in2it.cats.adapter.v2.service.PipelineserviceV2;

@Service
@RequiredArgsConstructor
public class PipelineServiceImplV2 implements PipelineserviceV2 {


    private final PipelineBuilder pipelineBuilder;

    private final PipelineRepository pipelineRepository;

    private final MongoTemplate mongoTemplate;

    private final ConnectorMasterStatusRepo connectorMasterStatusRepository;

    private final NodeConfigurationRepository nodeConfigurationRepo;

    private final ModelMapper mapper;

    @Override
    public ResponseDTO savePipeline(PipelineDTO pipelineDTO, Boolean isClone) {

        Map<String, Object> finalResponse = new HashMap<>();
        PipelineEntity pipelineEntity = null;
        if (isClone) {
            pipelineEntity = pipelineBuilder.clone(pipelineDTO);
            finalResponse.put(Constants.MESSAGE_FOR_PIPELINE, Constants.PIPELINE_CLONED_SUCCESSFULLY);
        } else if (pipelineDTO.getPipelineId() != null && !pipelineDTO.getPipelineId().isEmpty()) {
            PipelineEntity existingPipeline = pipelineRepository.findByPipelineId(pipelineDTO.getPipelineId());
            if (existingPipeline != null) {
                pipelineEntity = pipelineBuilder.update(pipelineDTO, existingPipeline);
                finalResponse.put(Constants.MESSAGE_FOR_PIPELINE, Constants.PIPELINE_UPDATED_SUCCESSFULLY);
            }
        } else {
            pipelineEntity = pipelineBuilder.create(pipelineDTO);
            finalResponse.put(Constants.MESSAGE_FOR_PIPELINE, Constants.PIPELINE_CREATED_SUCCESSFULLY);
        }

        finalResponse.put(Constants.PIPELINE_ID_CREATED, pipelineEntity!=null?pipelineEntity.getPipelineId():"");
        finalResponse.put(Constants.DESCRIPTION_FOR_INDEX, Constants.PIPELINE_SUCCESS_DESCRIPTION);
        return new ResponseDTO(true, finalResponse, null);
    }

    /**
     * get classification overview using pipeline id and nodeID
     */
    @Override
    public ResponseDTO getDataClassificationOverview(PipelineOverviewDTO overviewDTO) {

//        ClassificationOverviewDTO classificationOverviewDTO = new ClassificationOverviewDTO();
//
//        Optional<NodeConfigurationDataEntity> node = nodeConfigurationRepo.findByNodeIdAndPipelineId(overviewDTO.getNodeId(), overviewDTO.getPipelineId());
//
//        if (node == null || node.isEmpty()) {
//            throw new CatsCustomException(new IllegalArgumentException(Constants.NODE_NOT_FOUND), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
//        }
//
//        ClassificationEntity classification = node.get().getClassificationEntity();
//
//        if (classification == null) {
//            throw new CatsCustomException(new IllegalArgumentException(Constants.CLASSIFICATION_IS_NULL), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
//        }
//        List<ConfigurationDetails> details = classification.getDetails();
//
//        List<ClassificationSetting> listOfClassificationSettings = new ArrayList<>();
//        for (ConfigurationDetails configurationDetails : details) {
//
//            ClassificationSetting classificationSetting = new ClassificationSetting();
//
//            List<HeaderData> headers = configurationDetails.getHeaders();
//            List<QueryData> queryData = configurationDetails.getQueryData();
//            List<MetricCategory> metricesCategory = configurationDetails.getMetricesCategory();
//
//            List<HeaderList> headerDetails = headers.stream()
//                    .map(header -> new HeaderList(header.getFieldName(), header.getHeaderDataType())).collect(Collectors.toList());
//
//            List<QueryDataOverview> queryDataOverview = queryData.stream()
//                    .map(query -> new QueryDataOverview(query.getCondition(), query.getLogic(), query.getHeader(), query.getKeywords())).collect(Collectors.toList());
//
//            List<MetricCategoryOverview> metricCategoryOverviews = metricesCategory.stream()
//                    .map(metrice -> {
//                        MetricCategoryOverview categoryOverview = new MetricCategoryOverview();
//                        categoryOverview.setMetricCategoryName(metrice.getMetricCategoryName());
//                        List<MetricType> metricType = metrice.getMetricType();
//                        List<MetricTypeOverview> metricTypeOverview = metricType.stream().map(metric -> new MetricTypeOverview(metric.getMetricTypeName(), metric.getIsCustom())).collect(Collectors.toList());
//                        categoryOverview.setMetricType(metricTypeOverview);
//                        categoryOverview.setIsCustom(metrice.getIsCustom());
//                        return categoryOverview;
//                    }).collect(Collectors.toList());
//
//            classificationSetting.setMetricesCategory(metricCategoryOverviews);
//            classificationSetting.setHeaderList(headerDetails);
//            classificationSetting.setQueryData(queryDataOverview);
//            listOfClassificationSettings.add(classificationSetting);
//        }
//        classificationOverviewDTO.setClassificationSetting(listOfClassificationSettings);
//
//        return new ResponseDTO(true, classificationOverviewDTO, null);

        return new ResponseDTO(true, "Requirement has been changed we will provide data once new reqirement will come with wireframe.", null);
    }

    /**
     * These method is mainly used to get a list of pipelines.
     *
     * @param pipelineFilterDTO the filter object containing filter criteria.
     * @param pageNumber        the current page number for pagination.
     * @param pageSize          the number of records per page.
     * @param pipelineName      the search term for pipeline name.
     * @return the response containing the list of pipelines.
     */
    @Override
    @Transactional
    public ResponseDTO getPipelines(PipelineFilterDTO pipelineFilterDTO, int pageNumber, int pageSize, String pipelineName) {
        List<PipelineResponseDTO> pipelineResponseDTOS = new ArrayList<>();
        List<AggregationOperation> aggregationOperations = new ArrayList<>();
        boolean isFilterApplied = pipelineFilterDTO != null;
        if (isFilterApplied) {
            if (pipelineFilterDTO.getPipelineId() != null && !pipelineFilterDTO.getPipelineId().isEmpty()) {
                aggregationOperations.add(Aggregation.match(Criteria.where(Constants.FILTER_PIPELINE_ID).in(pipelineFilterDTO.getPipelineId())));
            }

            if (pipelineFilterDTO.getStatus() != null && !pipelineFilterDTO.getStatus().isEmpty()) {
                aggregationOperations.add(Aggregation.match(Criteria.where(Constants.FILTER_STATUS).in(pipelineFilterDTO.getStatus())));
            }

            if (pipelineFilterDTO.getCreatedDate() != null && !pipelineFilterDTO.getCreatedDate().isEmpty()) {
                aggregationOperations.add(Aggregation.match(Criteria.where(Constants.FILTER_CREATED_DATE).in(pipelineFilterDTO.getCreatedDate())));
            }

            if (pipelineFilterDTO.getUpdatedDate() != null && !pipelineFilterDTO.getUpdatedDate().isEmpty()) {
                aggregationOperations.add(Aggregation.match(Criteria.where(Constants.FILTER_UPDATE_DATE).in(pipelineFilterDTO.getUpdatedDate())));
            }

            if (pipelineFilterDTO.getOwners() != null && !pipelineFilterDTO.getOwners().isEmpty()) {
                aggregationOperations.add(Aggregation.match(Criteria.where(Constants.FILTER_OWNERS).in(pipelineFilterDTO.getOwners())));
            }

            if (pipelineFilterDTO.getCollaborators() != null && !pipelineFilterDTO.getCollaborators().isEmpty()) {
                aggregationOperations.add(Aggregation.match(Criteria.where(Constants.FILTER_COLLAB).in(pipelineFilterDTO.getCollaborators())));
            }
        }

        if (pipelineName != null && !pipelineName.isEmpty()) {
            String escapedPipelineName = Pattern.quote(pipelineName);
            aggregationOperations.add(Aggregation.match(Criteria.where(Constants.FILTER_PIPELINENAME).regex(".*" + escapedPipelineName + ".*", "i")));
        }

        Sort sort = Sort.by(Sort.Order.desc(Constants.FILTER_UPDATE_DATE));
        aggregationOperations.add(Aggregation.sort(sort));
        aggregationOperations.add(Aggregation.skip((long) pageNumber * pageSize));
        aggregationOperations.add(Aggregation.limit(pageSize));
        Aggregation aggregation = Aggregation.newAggregation(aggregationOperations);
        List<PipelineEntity> pipelineEntities = mongoTemplate.aggregate(aggregation, PipelineEntity.class, PipelineEntity.class).getMappedResults();

        if (pipelineEntities != null && !pipelineEntities.isEmpty()) {
            for (PipelineEntity entity : pipelineEntities) {
                pipelineResponseDTOS.add(mapToPipelineResponseDTO(entity));
            }
        }

        long totalCount;
        if (isFilterApplied || (pipelineName != null && !pipelineName.isEmpty())) {
            List<AggregationOperation> countOperations = new ArrayList<>();
            for (AggregationOperation operation : aggregationOperations) {
                String operationType = operation.getClass().getSimpleName();
                if (!operationType.equals(Constants.FILTER_SKIP) && !operationType.equals(Constants.FILTER_LIMIT)) {
                    countOperations.add(operation);
                }
            }
            countOperations.add(Aggregation.group().count().as(Constants.TOTAL_COUNT));
            Aggregation countAggregation = Aggregation.newAggregation(countOperations);
            Map<String, Object> countResult = mongoTemplate.aggregate(countAggregation, PipelineEntity.class, Map.class).getUniqueMappedResult();
            totalCount = countResult != null ? ((Number) countResult.get(Constants.TOTAL_COUNT)).longValue() : 0L;

        } else {
            totalCount = pipelineRepository.count();
        }

        Map<String, Object> finalPipelineData = new HashMap<>();
        finalPipelineData.put("pipelines", pipelineResponseDTOS);
        finalPipelineData.put(Constants.TOTAL_PAGES, (int) Math.ceil((double) totalCount / pageSize));
        finalPipelineData.put(Constants.TOTAL_COUNT, totalCount);

        return new ResponseDTO(true, finalPipelineData, null);
    }

    /**
     * Maps a PipelineEntity object to PipelineResponseDTO.
     *
     * @param entity the pipeline entity to map.
     * @return the mapped PipelineResponseDTO.
     */
    private PipelineResponseDTO mapToPipelineResponseDTO(PipelineEntity entity) {
        PipelineResponseDTO dto = new PipelineResponseDTO();
        dto.setId(entity.getId());
        dto.setPipelineId(entity.getPipelineId());
        dto.setPipelineName(entity.getPipelineName());
        PipelineStatusDTO pipelineStatusDTO = new PipelineStatusDTO();
        pipelineStatusDTO.setName(entity.getPipelineStatus());
        pipelineStatusDTO.setIcon(connectorMasterStatusRepository.findByName(entity.getPipelineStatus()).getIcon());
        dto.setStatus(pipelineStatusDTO);
        dto.setCreatedDate(LocatDateAndTimeUtils.localDateAndTime_7(entity.getCreatedDate()));
        dto.setUpdatedDate(LocatDateAndTimeUtils.localDateAndTime_7(entity.getUpdatedDate()));
        dto.setOwners("NA");
        dto.setCollaborators("NA");
        dto.setVersionAndStage(entity.getVersionAndStage());
        dto.setGroupId(entity.getGroupId());
        dto.setConnectionId(entity.getConnectionId());
        dto.setAffected(entity.isAffected());
        return dto;
    }

    /**
     * Api to get all the current pipelines
     * @param page
     * @param size
     * @return
     */
    /**
     * Api to get all the current pipelines
     *
     * @param page
     * @param size
     * @return
     */
    @Override
    public ResponseDTO getCurrentPipelineList(int page, int size, String pipelineName) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, Constants.UPDATED_DATE));

        Optional<ConnectionMasterStatus> connectionMasterStatusOpt =
                Optional.ofNullable(connectorMasterStatusRepository.findByName("Live"));

        ConnectionMasterStatus statusEntity = connectionMasterStatusOpt.get();
        ObjectId pipelineStatusId = new ObjectId(statusEntity.getId());
        Criteria stageAndStatusLive = new Criteria().andOperator(
                Criteria.where("stage").is("live"),
                Criteria.where("pipelineStatus.$id").is(pipelineStatusId)
        );
        Criteria currentTagTrue = Criteria.where("currentTag").is(true);

        Criteria baseCriteria = new Criteria().orOperator(stageAndStatusLive, currentTagTrue);

        Criteria finalCriteria;
        if (pipelineName != null && !pipelineName.trim().isEmpty()) {
            finalCriteria = new Criteria().andOperator(
                    baseCriteria,
                    Criteria.where("pipeline_name").regex(".*" + Pattern.quote(pipelineName.trim()) + ".*", "i")
            );
        } else {
            finalCriteria = baseCriteria;
        }
        Query query = new Query(finalCriteria).with(pageable);
        List<PipelineEntity> pipelines = mongoTemplate.find(query, PipelineEntity.class);
        long totalCount = mongoTemplate.count(new Query(finalCriteria), PipelineEntity.class);

        List<PipelineResponseDTO> pipelineResponseDTOS = pipelines.stream()
                .map(this::mapToPipelineResponseDTO)
                .toList();

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("pipelines", pipelineResponseDTOS);
        responseMap.put(Constants.TOTAL_COUNT, totalCount);

        return new ResponseDTO(true, responseMap, null);
    }

    /**
     * This method returns list of pipeline associated with connection id;
     */
    @Override
    public ResponseDTO getPipelineWithConnectionId(String connectionId, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, Constants.UPDATED_DATE));

        Page<PipelineEntity> pipelinePage = pipelineRepository.findByConnectionId(connectionId, pageable);
        List<PipelineEntity> pipelines = pipelinePage.getContent();

        List<PipelineResponseDTO> pipelineResponseDTOS = pipelines.stream().map(this::mapToPipelineResponseDTO)
                .toList();

        Map<String, Object> response = new HashMap<>();
        response.put("pipelines", pipelineResponseDTOS);
        response.put(Constants.TOTAL_COUNT, pipelinePage.getTotalElements());

        return new ResponseDTO(true, response, null);

    }

    @Override
    public ResponseDTO getPipelineWithConnectionIdList(String connectionId) {

        List<PipelineEntity> pipelinePageList = pipelineRepository.findAllByConnectionId(connectionId);
        List<String> pipelineIdList = new ArrayList<>();
        for (PipelineEntity entity : pipelinePageList) {
            pipelineIdList.add(entity.getPipelineId());
        }

        return new ResponseDTO(true, pipelineIdList, null);

    }
    /**
     * This method take connection id in parameter and check any live pipeline exist for that connection id
     * it return true if exist otherwise it return false.
     */
    @Override
    public ResponseDTO isLivePipelineExistWithConnectionId(String connectionId) {
//        ConnectionMasterStatus status = connectorMasterStatusRepository.findByName(ConnectionStatusEnum.LIVE.getValue());
        List<PipelineEntity> livePipelines = pipelineRepository.findByConnectionIdAndPipelineStatus(connectionId, ConnectionStatusEnum.LIVE.getValue());
        if (livePipelines.isEmpty()) return new ResponseDTO(true, false, null);
        return new ResponseDTO(true, true, null);
    }

    /**
     * These method is used to get by pipeline by its ID
     *
     * @param pipelineID,
     * @return
     */
    @Override
    public ResponseDTO getPipelineById(String pipelineID) {
        PipelineEntity pipelineEntity = pipelineRepository.findById(pipelineID).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_NOT_FOUND), HttpStatus.NOT_FOUND.toString(), "pipeline.does.not.exist"));
        PipelineByIdDTO pipelineResponseDto = new PipelineByIdDTO();
        pipelineResponseDto.setId(pipelineEntity.getId());
        pipelineResponseDto.setPipelineId(pipelineEntity.getPipelineId());
        pipelineResponseDto.setPipelineName(pipelineEntity.getPipelineName());
        pipelineResponseDto.setNodes(pipelineEntity.getNodes());
        pipelineResponseDto.setLinks(pipelineEntity.getLinks());

        PipelineStatusDTO pipelineStatusDTO = new PipelineStatusDTO();
        pipelineStatusDTO.setName(pipelineEntity.getPipelineStatus());
        pipelineStatusDTO.setIcon(connectorMasterStatusRepository.findByName(pipelineEntity.getPipelineStatus()).getIcon());
        pipelineResponseDto.setStatus(pipelineStatusDTO);
        pipelineResponseDto.setCreatedDate(LocatDateAndTimeUtils.localDateAndTime_7(pipelineEntity.getCreatedDate()));
        pipelineResponseDto.setUpdatedDate(LocatDateAndTimeUtils.localDateAndTime_7(pipelineEntity.getUpdatedDate()));
        pipelineResponseDto.setOwners("NA");
        pipelineResponseDto.setCollaborators("NA");
        return new ResponseDTO(true, pipelineResponseDto, null);
    }

    @Override
    public ResponseDTO restorePipeline(String sourcePipelineId, String targetPipelineId) {
        PipelineEntity sourcePipelineEntity = pipelineRepository.findByPipelineId(sourcePipelineId);
        PipelineEntity targetPipelineEntity = pipelineRepository.findByPipelineId(targetPipelineId);

        String sourceStage = sourcePipelineEntity.getStage();
        String sourceStatus = sourcePipelineEntity.getPipelineStatus();

        String targetStage = targetPipelineEntity.getStage();
        String targetStatus = targetPipelineEntity.getPipelineStatus();

        if (!sourcePipelineEntity.isCurrentTag() || !sourcePipelineEntity.getGroupId().equals(targetPipelineEntity.getGroupId()) || sourceStatus.equals(ConnectionStatusEnum.DRAFT.getValue()) || targetStatus.equals(ConnectionStatusEnum.DRAFT.getValue())) {
            throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.RESTORE_VERIFICATION.getValue()), HttpStatus.NOT_ACCEPTABLE.toString(), "restore.verification");
        }

        if (sourceStage.equals(StageEnum.ALPHA.getValue())) {
            if (targetStage.equals(StageEnum.ALPHA.getValue()) || targetStage.equals(StageEnum.BETA.getValue()) || targetStage.equals(StageEnum.RC.getValue()) || targetStage.equals(StageEnum.LIVE.getValue())) {
                targetPipelineEntity.setCurrentTag(true);
                sourcePipelineEntity.setCurrentTag(false);
                pipelineRepository.save(targetPipelineEntity);
                pipelineRepository.save(sourcePipelineEntity);
            } else {
                throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.FAILED_TO_RESTORE_PIPELINE.getValue()), HttpStatus.EXPECTATION_FAILED.toString(), "failed.to.restore.pipeline");
            }

        } else if (sourceStage.equals(StageEnum.BETA.getValue())) {
            if (targetStage.equals(StageEnum.BETA.getValue()) || targetStage.equals(StageEnum.RC.getValue()) || targetStage.equals(StageEnum.LIVE.getValue())) {
                targetPipelineEntity.setCurrentTag(true);
                sourcePipelineEntity.setCurrentTag(false);
                pipelineRepository.save(targetPipelineEntity);
                pipelineRepository.save(sourcePipelineEntity);
            } else {
                throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.FAILED_TO_RESTORE_PIPELINE.getValue()), HttpStatus.EXPECTATION_FAILED.toString(), "failed.to.restore.pipeline");
            }
        } else if (sourceStage.equals(StageEnum.RC.getValue())) {
            if (targetStage.equals(StageEnum.RC.getValue()) || targetStage.equals(StageEnum.LIVE.getValue())) {
                targetPipelineEntity.setCurrentTag(true);
                sourcePipelineEntity.setCurrentTag(false);
                pipelineRepository.save(targetPipelineEntity);
                pipelineRepository.save(sourcePipelineEntity);
            } else {
                throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.FAILED_TO_RESTORE_PIPELINE.getValue()), HttpStatus.EXPECTATION_FAILED.toString(), "failed.to.restore.pipeline");
            }
        } else if (sourceStage.equals(StageEnum.LIVE.getValue())) {
            if (targetStage.equals(StageEnum.LIVE.getValue())) {
                if (sourceStatus.equals(ConnectionStatusEnum.LIVE.getValue())) {
                    if (targetStatus.equals(ConnectionStatusEnum.LIVE.getValue())) {
                        targetPipelineEntity.setCurrentTag(true);
                        sourcePipelineEntity.setCurrentTag(false);
                        pipelineRepository.save(targetPipelineEntity);
                        pipelineRepository.save(sourcePipelineEntity);
                    } else {
                        throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.FAILED_TO_RESTORE_PIPELINE.getValue()), HttpStatus.EXPECTATION_FAILED.toString(), "failed.to.restore.pipeline");
                    }
                } else {
                    targetPipelineEntity.setCurrentTag(true);
                    sourcePipelineEntity.setCurrentTag(false);
                    pipelineRepository.save(targetPipelineEntity);
                    pipelineRepository.save(sourcePipelineEntity);
                }
            } else {
                throw new CatsCustomException(new IllegalArgumentException(ExceptionMessageEnum.FAILED_TO_RESTORE_PIPELINE.getValue()), HttpStatus.EXPECTATION_FAILED.toString(), "failed.to.restore.pipeline");
            }
        }
        // groupId must be same
        return new ResponseDTO(true, "Pipeline Restored Successfully", null);
    }

    /**
     * This service is made to fetch all data of pipelines by using logid
     *
     * @param indexName
     * @param page
     * @param size
     * @return
     * @throws ParseException
     */


    @Override
    public ResponseDTO getDataPipeline(String indexName, int page, int size) throws ParseException {

        int totalSize = 0;
        int totalCount = 0;
        if (page >= 0) totalSize = (page + 1) * size;

        List<DataPipelineResponseDTO> response = new ArrayList<>(totalSize);

        List<PipelineEntity> allPipelines = pipelineRepository.findByIndexName(indexName.toUpperCase());

        for (PipelineEntity pipeline : allPipelines) {
            totalCount += 1;
            DataPipelineResponseDTO dataPipelineResponseDTO = new DataPipelineResponseDTO(pipeline.getPipelineId(), pipeline.getPipelineName(), new DataPipelineResponseDTO.Status(pipeline.getPipelineStatus(), connectorMasterStatusRepository.findByName(pipeline.getPipelineStatus()).getIcon()), LocatDateAndTimeUtils.localDateAndTime_7(pipeline.getCreatedDate()), LocatDateAndTimeUtils.localDateAndTime_7(pipeline.getUpdatedDate()));
            response.add(dataPipelineResponseDTO);
        }
        Map<String, Object> finalResponse = new HashMap<>();
        finalResponse.put(Constants.TOTAL_COUNT, totalCount);
        if (response.size() >= page * size)
            finalResponse.put(Constants.MESSAGE, response.subList(page * size, ((page * size + size) <= response.size() ? page * size + size : response.size())));
        else finalResponse.put(Constants.MESSAGE, new ArrayList<>());

        return new ResponseDTO(true, finalResponse, null);
    }

    @Override
    public ResponseDTO getPipelineInfo(String pipelineId) {
        deleteUnusedConfigNode(pipelineId);
        PipelineEntity pipelineInfo = pipelineRepository.findByPipelineId(pipelineId);
        if (pipelineInfo == null)
            throw new CatsCustomException(new IllegalArgumentException(Constants.PIPELINE_NOT_FOUND), HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");
        PipelineDTO pipelineDTO = mapper.map(pipelineInfo, PipelineDTO.class);
        return new ResponseDTO(true, pipelineDTO, null);
    }

    private void deleteUnusedConfigNode(String pipelineId) {

        PipelineEntity pipelineNodes = pipelineRepository.findByPipelineId(pipelineId);
        if (pipelineNodes != null) {
            List<String> nodeIdsToDelete = nodeConfigurationRepo.findByPipelineId(pipelineId)
                    .stream()
                    .filter(nodes -> pipelineNodes.getNodes().stream().noneMatch(node -> node.get(Constants.NODE_IDS).equals(nodes.getNodeId())))
                    .map(NodeConfigurationDataEntity::getNodeId).toList();

            nodeConfigurationRepo.deleteByNodeIdIn(nodeIdsToDelete);
        }

    }
}
