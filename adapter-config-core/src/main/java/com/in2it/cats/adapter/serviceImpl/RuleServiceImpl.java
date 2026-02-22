package com.in2it.cats.adapter.serviceImpl;

import static com.in2it.cats.adapter.serviceImpl.RulePostServiceImpl.mapToFilterGroup;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.lucene.search.TotalHits;
import org.bson.Document;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregation;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeValuesSourceBuilder;
import org.elasticsearch.search.aggregations.bucket.composite.TermsValuesSourceBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.AlarmRulesResponseDTO;
import com.in2it.cats.adapter.dto.AlarmTemplatesResponseDTO;
import com.in2it.cats.adapter.dto.AlarmThresholdConditionDTO;
import com.in2it.cats.adapter.dto.BuilderModeDTO;
import com.in2it.cats.adapter.dto.DataLakeMasterDTO;
import com.in2it.cats.adapter.dto.DataPipelinesStructureDTO;
import com.in2it.cats.adapter.dto.ElasticSearchResponseDTO;
import com.in2it.cats.adapter.dto.HeaderSuggestionDTO;
import com.in2it.cats.adapter.dto.MasterDataDTO;
import com.in2it.cats.adapter.dto.MetricCategoryStructureDTO;
import com.in2it.cats.adapter.dto.MetricsStructureDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RuleConditionDTO;
import com.in2it.cats.adapter.dto.RuleQueryDTO;
import com.in2it.cats.adapter.dto.RuleSeverityMasterDTO;
import com.in2it.cats.adapter.dto.RuleTemplateEditDTO;
import com.in2it.cats.adapter.dto.RuleTypeDTO;
import com.in2it.cats.adapter.entity.ClassificationEntity;
import com.in2it.cats.adapter.entity.DataPipelinesStructure;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.MetricCategoryStructure;
import com.in2it.cats.adapter.entity.MetricsStructure;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.RuleBuilderEntity;
import com.in2it.cats.adapter.entity.RuleTemplateEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.AlarmThresholdConditionEntity;
import com.in2it.cats.adapter.master.entity.AlarmTypeMaster;
import com.in2it.cats.adapter.master.entity.BuilderModeEntity;
import com.in2it.cats.adapter.master.entity.DataLakeCategoryMaster;
import com.in2it.cats.adapter.master.entity.ResolutionModeMasterDataEntity;
import com.in2it.cats.adapter.master.entity.RuleSeverityMaster;
import com.in2it.cats.adapter.master.entity.RuleTypeEntity;
import com.in2it.cats.adapter.repo.AlarmThresholdConditionRepository;
import com.in2it.cats.adapter.repo.AlarmTypeMasterRepository;
import com.in2it.cats.adapter.repo.BuilderModeRepository;
import com.in2it.cats.adapter.repo.DataLakeCategoryMasterRepository;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.ResolutionModeRepository;
import com.in2it.cats.adapter.repo.RuleBuilderRepository;
import com.in2it.cats.adapter.repo.RuleSeverityMasterRepository;
import com.in2it.cats.adapter.repo.RuleTemplateRepository;
import com.in2it.cats.adapter.repo.RuleTypeRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.RuleService;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchDTO;
import com.in2it.cats.workstation.elastic.module.service.ElasticSearchService;

@Service
@RequiredArgsConstructor
@ComponentScan(basePackages = "com.in2it.cats.workstation.elastic.module")
public class RuleServiceImpl implements RuleService {

    private static final Logger LOG = LogManager.getLogger(RuleServiceImpl.class);

    private final DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;

    private final MappingOfIndexRepository mappingOfIndexRepository;

    private final PipelineRepository pipelineRepository;

    private final BuilderModeRepository builderModeRepository;

    private final ResolutionModeRepository resolutionModeRepository;

    private final RuleTypeRepository ruleTypeRepository;

    private final NodeConfigurationRepository nodeConfigurationRepository;

    private final MongoTemplate mongoTemplate;

    private final WarehouseIndexSetRepository warehouseIndexSetRepository;

    private final AlarmTypeMasterRepository alarmTypeMasterRepository;

    private final AlarmThresholdConditionRepository alarmThresholdConditionRepository;

    private final RestHighLevelClient restHighLevelClient;

    private final RuleTemplateRepository ruleTemplateRepository;

    private final RuleBuilderRepository ruleBuilderRepository;

    private final RuleSeverityMasterRepository ruleSeverityMasterRepository;

    private final ElasticSearchService elasticSearchService;

    private final ModelMapper mapper;

    @Override
    public ResponseDTO getAllDataLakeDropdown() {
        List<DataLakeCategoryMaster> lakeCategoryMasters = dataLakeCategoryMasterRepository.findAll();
        List<DataLakeMasterDTO> dataLakeMasterList = lakeCategoryMasters.stream().map(master -> {
            DataLakeMasterDTO lakeMasterDTO = new DataLakeMasterDTO();
            lakeMasterDTO.setId(master.getId());
            lakeMasterDTO.setName(master.getTitle());
            return lakeMasterDTO;
        }).toList();
        return new ResponseDTO(true, dataLakeMasterList, null);
    }

    @Override
    public ResponseDTO pipelineIdsWithDataLak(List<String> dataLakeIds) {
        List<Map<String, List<String>>> result = new ArrayList<>();
        for (String dataLakeId : dataLakeIds) {
            List<MappingOfIndexEntity> byDataLakeId = mappingOfIndexRepository.findByDataLakeId(dataLakeId);
            Map<String, List<String>> piplineIds = byDataLakeId.stream().collect(Collectors.toMap(MappingOfIndexEntity::getDataLakeTitle, conn -> pipelineRepository.findAllByConnectionId(conn.getConnectionId()).stream().filter(pipeline -> pipeline.getNodes() != null && pipeline.getNodes().stream().anyMatch(node -> node.containsValue(Constants.DESTINATION))).map(PipelineEntity::getPipelineId).toList(), (existing, replacement) -> {
                existing.addAll(replacement);
                return existing;
            })).entrySet().stream().filter(entry -> entry.getKey() != null).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            result.add(piplineIds);
        }

        return new ResponseDTO(true, result, null);
    }


    @Override
    public ResponseDTO getAllBuilderMode() {
        List<BuilderModeEntity> all = builderModeRepository.findAll();
        return new ResponseDTO(true, all, null);
    }


    @Override
    public ResponseDTO getAllRuleTypes() {
        List<RuleTypeEntity> ruleTypes = ruleTypeRepository.findAll();
        List<RuleTypeDTO> ruleTypeDtos = ruleTypes.stream().map(ruleType -> mapper.map(ruleType, RuleTypeDTO.class)).toList();
        return new ResponseDTO(true, ruleTypeDtos, null);
    }

    @Override
    public ResponseDTO getResolutionModes() {
        return new ResponseDTO(true, resolutionModeRepository.findAll(), null);

    }

    @Override
    public ResponseDTO isUniqueRuleName(String ruleName) {
        if (!ruleBuilderRepository.existsByRuleName(ruleName) && !ruleTemplateRepository.existsByRuleName(ruleName)) {
            return new ResponseDTO(true, false, null);
        }
        return new ResponseDTO(true, true, null);
    }

    @Override
    public ResponseDTO getAllMetrices(List<String> pipelineids) {
        Map<String, Object> response = new HashMap<>();
        return new ResponseDTO(true, response, null);
    }

    @Override
    public ResponseDTO getClassificationHeaders(List<String> pipelineIds) {
        Set<String> uniqueHeaders = new HashSet<>();
        for (String pipelineId : pipelineIds) {
            List<NodeConfigurationDataEntity> nodeConfigs = nodeConfigurationRepository.findByPipelineId(pipelineId);
            nodeConfigs.forEach(config -> addHeadersFromClassification(config, uniqueHeaders));
        }
        return new ResponseDTO(true, uniqueHeaders, null);
    }

    private void addHeadersFromClassification(NodeConfigurationDataEntity config, Set<String> headers) {
    }

    @Override
    public ResponseDTO getRuleConditions(RuleConditionDTO ruleConditionDTO) {
        Map<String, List<ClassificationEntity.QueryData>> dataMap = new HashMap<>();
        return new ResponseDTO(true, dataMap, null);
    }

    @Override
    public ResponseDTO getHeaderSuggestion(HeaderSuggestionDTO headerSuggestionDTO, int size) {
        List<String> listOfIndex = new ArrayList<>();
        List<WarehouseIndexSetEntity> wareHouseIndexSetList = warehouseIndexSetRepository.findByPipelineId(headerSuggestionDTO.getPipelineId());
        for (WarehouseIndexSetEntity warehouseIndexSet : wareHouseIndexSetList) {
            Set<String> indices = new HashSet<>();
            for (Indices index : warehouseIndexSet.getIndicesList()) {
                indices.add(index.getIndexName());
            }
            listOfIndex.addAll(indices);
        }

        String fieldName = headerSuggestionDTO.getHeaderName();
        String searchValue = headerSuggestionDTO.getSearchValue();

        Map<String, Object> afterKey = (headerSuggestionDTO.getAfterKey() == null || headerSuggestionDTO.getAfterKey().isEmpty()) ? null : Collections.singletonMap("unique_" + fieldName, headerSuggestionDTO.getAfterKey());

        List<String> lsIndex = listOfIndex.stream().map(String::toLowerCase).toList();
        String[] indices = lsIndex.toArray(new String[0]);

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices(indices);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        if (searchValue != null && !searchValue.isEmpty()) {
            searchSourceBuilder.query(QueryBuilders.matchQuery(fieldName, searchValue));
        } else {
            searchSourceBuilder.query(QueryBuilders.existsQuery(fieldName));
        }

        List<CompositeValuesSourceBuilder<?>> sources = new ArrayList<>();
        TermsValuesSourceBuilder termsValuesSourceBuilder = new TermsValuesSourceBuilder(Constants.UNIQUE + fieldName).field(fieldName).missingBucket(false);
        sources.add(termsValuesSourceBuilder);
        CompositeAggregationBuilder compositeAggregation = AggregationBuilders.composite(Constants.UNIQUE + fieldName, sources).size(size);
        if (afterKey != null) {
            compositeAggregation.aggregateAfter(afterKey);
        }
        searchSourceBuilder.aggregation(compositeAggregation);
        searchRequest.source(searchSourceBuilder);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e, HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
        CompositeAggregation aggregation = searchResponse.getAggregations().get(Constants.UNIQUE + fieldName);
        List<String> uniqueValues = new ArrayList<>();
        for (CompositeAggregation.Bucket bucket : aggregation.getBuckets()) {
            Object keyValue = bucket.getKey().get(Constants.UNIQUE + fieldName);
            if (keyValue != null) {
                uniqueValues.add(keyValue.toString());
            }
        }

        Map<String, Object> newAfterKey = null;
        if (!aggregation.getBuckets().isEmpty()) {
            newAfterKey = aggregation.getBuckets().get(aggregation.getBuckets().size() - 1).getKey();
        }
        Map<String, Object> finalResponse = new HashMap<>();
        finalResponse.put(Constants.HEADERS_VALUES, uniqueValues);
        finalResponse.put(Constants.TOTAL_COUNT, uniqueValues.size());
        finalResponse.put(Constants.AFTER_KEY, newAfterKey);

        return new ResponseDTO(true, finalResponse, null);
    }

    @Override
    public ResponseDTO getAlarmRules(int pageNumber, int pageSize, String ruleName) {
        List<AlarmRulesResponseDTO> response = new ArrayList<>();
        int totalCount = 0;
        List<AggregationOperation> aggregationOperations = new ArrayList<>();
        if (ruleName != null && !ruleName.isEmpty()) {
            String escapedRuleName = Pattern.quote(ruleName);
            if (ruleName.matches("^[^a-zA-Z0-9]+$")) {
                LinkedHashMap<String, Object> data = new LinkedHashMap<>();
                data.put(Constants.COUNT, 0);
                data.put(Constants.FILTER_DATA, response);
                return new ResponseDTO(true, data, null);
            }
            MatchOperation matchByConnectionName = Aggregation.match(Criteria.where(Constants.RULE_NAME).regex(".*" + escapedRuleName + ".*", "i"));
            aggregationOperations.add(matchByConnectionName);
        }

        // sorting by adapter name
        Sort sort = Sort.by(Sort.Order.desc(Constants.UPDATED_AT));
        aggregationOperations.add(Aggregation.sort(sort));

        List<AggregationOperation> countAggregationOperations = new ArrayList<>(aggregationOperations);

        aggregationOperations.add(Aggregation.skip((long) pageNumber * pageSize));
        aggregationOperations.add(Aggregation.limit(pageSize));

        Aggregation aggregation = Aggregation.newAggregation(aggregationOperations);
        List<RuleBuilderEntity> result = mongoTemplate.aggregate(aggregation, RuleBuilderEntity.class, RuleBuilderEntity.class).getMappedResults();

        countAggregationOperations.add(Aggregation.count().as(Constants.TOTAL));
        Aggregation countAggregation = Aggregation.newAggregation(countAggregationOperations);
        // Fetch the count
        Document documents = mongoTemplate.aggregate(countAggregation, RuleBuilderEntity.class, Document.class).getUniqueMappedResult();
        totalCount = documents != null ? (documents.get(Constants.TOTAL) instanceof Integer ? (Integer) documents.get(Constants.TOTAL) : Math.toIntExact((Long) documents.get(Constants.TOTAL))) : 0;

        for (RuleBuilderEntity alarm : result) {
            AlarmRulesResponseDTO responseHelper = new AlarmRulesResponseDTO();
            responseHelper.setId(alarm.getId());
            responseHelper.setLastUpdatedTime(LocatDateAndTimeUtils.localDateAndTime_7(alarm.getUpdatedAt()));
            responseHelper.setRuleName(alarm.getRuleName());
            RuleSeverityMaster ruleSeverityMaster = ruleSeverityMasterRepository.findById(alarm.getSeverityId()).get();
            RuleSeverityMasterDTO ruleSeverityMasterDTO = mapper.map(ruleSeverityMaster, RuleSeverityMasterDTO.class);
            responseHelper.setSeverity(ruleSeverityMasterDTO);
            List<String> dataSources = new ArrayList<>();
            for (String sourceId : alarm.getDwSourceIds()) {
                DataLakeCategoryMaster dataLakeCategoryMaster = dataLakeCategoryMasterRepository.findById(sourceId).get();
                dataSources.add(dataLakeCategoryMaster.getTitle());
            }
            responseHelper.setDataSource(dataSources);
            List<String> pipelines = new ArrayList<>();
            for (DataPipelinesStructure pipeline : alarm.getPipelines()) {
                pipelines.addAll(pipeline.getPipelineIds());
            }
            responseHelper.setPipeline(pipelines);
            if (ruleTypeRepository.findById(alarm.getRuleType()).isEmpty()) {
                throw new CatsCustomException(new IllegalArgumentException(Constants.RULE_TYPE_CANNOT_BE_NULL), HttpStatus.BAD_REQUEST.toString(), "object.not.null");
            }
            responseHelper.setRuleType(ruleTypeRepository.findById(alarm.getRuleType()).get().getRuleType());
            responseHelper.setStatus(alarm.isStatus());

            response.add(responseHelper);
        }
        Map<String, Object> finalResponse = new HashMap<>();
        finalResponse.put(Constants.TOTAL_COUNT, totalCount);
        finalResponse.put(Constants.DATA_KEY, response);

        return new ResponseDTO(true, finalResponse, null);
    }

    @Override
    public ResponseDTO getAlarmTemplates(int pageNumber, int pageSize, String ruleName) {
        List<AlarmTemplatesResponseDTO> response = new ArrayList<>();
        int totalCount = 0;
        List<AggregationOperation> aggregationOperations = new ArrayList<>();
        if (ruleName != null && !ruleName.isEmpty()) {
            String escapedRuleName = Pattern.quote(ruleName);
            if (ruleName.matches("^[^a-zA-Z0-9]+$")) {
                LinkedHashMap<String, Object> data = new LinkedHashMap<>();
                data.put(Constants.COUNT, 0);
                data.put(Constants.FILTER_DATA, response);
                return new ResponseDTO(true, data, null);
            }
            MatchOperation matchByConnectionName = Aggregation.match(Criteria.where(Constants.RULE_NAME).regex(".*" + escapedRuleName + ".*", "i"));
            aggregationOperations.add(matchByConnectionName);
        }

        // sorting by adapter name
        Sort sort = Sort.by(Sort.Order.desc(Constants.UPDATED_AT));
        aggregationOperations.add(Aggregation.sort(sort));

        List<AggregationOperation> countAggregationOperations = new ArrayList<>(aggregationOperations);

        aggregationOperations.add(Aggregation.skip((long) pageNumber * pageSize));
        aggregationOperations.add(Aggregation.limit(pageSize));

        Aggregation aggregation = Aggregation.newAggregation(aggregationOperations);
        List<RuleTemplateEntity> result = mongoTemplate.aggregate(aggregation, RuleTemplateEntity.class, RuleTemplateEntity.class).getMappedResults();

        countAggregationOperations.add(Aggregation.count().as(Constants.TOTAL));
        Aggregation countAggregation = Aggregation.newAggregation(countAggregationOperations);
        // Fetch the count
        Document documents = mongoTemplate.aggregate(countAggregation, RuleTemplateEntity.class, Document.class).getUniqueMappedResult();
        totalCount = documents != null ? (documents.get(Constants.TOTAL) instanceof Integer ? (Integer) documents.get(Constants.TOTAL) : Math.toIntExact((Long) documents.get(Constants.TOTAL))) : 0;

        for (RuleTemplateEntity alarm : result) {
            AlarmTemplatesResponseDTO responseHelper = new AlarmTemplatesResponseDTO();
            responseHelper.setId(alarm.getId());
            responseHelper.setLastUpdatedTime(LocatDateAndTimeUtils.localDateAndTime_7(alarm.getUpdatedAt()));
            responseHelper.setRuleName(alarm.getRuleName());
            RuleSeverityMaster ruleSeverityMaster = ruleSeverityMasterRepository.findById(alarm.getSeverityId()).get();
            RuleSeverityMasterDTO ruleSeverityMasterDTO = mapper.map(ruleSeverityMaster, RuleSeverityMasterDTO.class);
            responseHelper.setSeverity(ruleSeverityMasterDTO);
            List<String> dataSources = new ArrayList<>();
            for (String sourceId : alarm.getDwSourceIds()) {
                DataLakeCategoryMaster dataLakeCategoryMaster = dataLakeCategoryMasterRepository.findById(sourceId).get();
                dataSources.add(dataLakeCategoryMaster.getTitle());
            }
            responseHelper.setDataSource(dataSources);
            List<String> pipelines = new ArrayList<>();
            for (DataPipelinesStructure pipeline : alarm.getPipelines()) {
                pipelines.addAll(pipeline.getPipelineIds());
            }
            responseHelper.setPipeline(pipelines);
            if (ruleTypeRepository.findById(alarm.getRuleType()).isEmpty()) {
                throw new CatsCustomException(new IllegalArgumentException(Constants.RULE_TYPE_CANNOT_BE_NULL), HttpStatus.BAD_REQUEST.toString(), "object.not.null");
            }
            responseHelper.setRuleType(ruleTypeRepository.findById(alarm.getRuleType()).get().getRuleType());
            responseHelper.setStatus(alarm.isStatus());
            responseHelper.setAuthor(alarm.getAuthor());

            response.add(responseHelper);
        }
        Map<String, Object> finalResponse = new HashMap<>();
        finalResponse.put(Constants.TOTAL_COUNT, totalCount);
        finalResponse.put(Constants.DATA_KEY, response);

        return new ResponseDTO(true, finalResponse, null);
    }

    @Override
    public ResponseDTO getAlarmThresholdCondition() {
        return new ResponseDTO(true, alarmThresholdConditionRepository.findAll(), null);
    }

    @Override
    public ResponseDTO getRuleTemplateData(String templateID) {
        Optional<RuleTemplateEntity> ruleTemplateEntityOptional = ruleTemplateRepository.findById(templateID);
        if (!ruleTemplateEntityOptional.isPresent()) {
            throw new CatsCustomException(new IllegalArgumentException("Rule Template not found"), HttpStatus.NOT_FOUND.toString(), "rule.template.not.found");
        }
        RuleTemplateEditDTO ruleTemplateEditDTO = new RuleTemplateEditDTO();
        RuleTemplateEntity ruleTemplateEntity = ruleTemplateEntityOptional.get();
        BeanUtils.copyProperties(ruleTemplateEntity, ruleTemplateEditDTO);

        List<MetricsStructure> metrics = ruleTemplateEntity.getMetrics();
        List<MetricsStructureDTO> metricsDTO = new ArrayList<>();
        for (MetricsStructure metric : metrics) {
            MetricsStructureDTO metricsStructureDTO = new MetricsStructureDTO();
            List<MetricCategoryStructure> metricCategories = metric.getMetricCategories();
            List<MetricCategoryStructureDTO> metricCategoriesDTOList = new ArrayList<>();
            for (MetricCategoryStructure metricCategory : metricCategories) {
                MetricCategoryStructureDTO metricCategoryStructureDTO = mapper.map(metricCategory, MetricCategoryStructureDTO.class);
                metricCategoriesDTOList.add(metricCategoryStructureDTO);
            }
            metricsStructureDTO.setPipelineId(metric.getPipelineId());
            metricsStructureDTO.setMetricCategories(metricCategoriesDTOList);
            metricsDTO.add(metricsStructureDTO);
        }
        ruleTemplateEditDTO.setMetrics(metricsDTO);

        List<DataPipelinesStructure> pipelines = ruleTemplateEntity.getPipelines();
        List<DataPipelinesStructureDTO> pipelinesDTOList = new ArrayList<>();
        for (DataPipelinesStructure pipeline : pipelines) {
            DataPipelinesStructureDTO pipelineDTO = mapper.map(pipeline, DataPipelinesStructureDTO.class);
            pipelinesDTOList.add(pipelineDTO);

        }
        ruleTemplateEditDTO.setPipelines(pipelinesDTOList);

        ruleTemplateEditDTO.setConditions(ruleTemplateEntity.getConditionsForPreview());

        String ruleTypeId = ruleTemplateEntity.getRuleType();
        Optional<RuleTypeEntity> ruleTypeEntity = ruleTypeRepository.findById(ruleTypeId);
        if (!ruleTypeEntity.isPresent()) {
            throw new CatsCustomException(new IllegalArgumentException("Rule Type not found"), HttpStatus.NOT_FOUND.toString(), "rule.type.not.found");
        }
        RuleTypeEntity typeEntity = ruleTypeEntity.get();
        RuleTypeDTO ruleTypeDTO = mapper.map(typeEntity, RuleTypeDTO.class);
        ruleTemplateEditDTO.setRuleType(ruleTypeDTO);

        List<String> dwSourceIds = ruleTemplateEntity.getDwSourceIds();
        List<DataLakeMasterDTO> dataLakeMasterDTOList = new ArrayList<DataLakeMasterDTO>();
        for (String dwSourceId : dwSourceIds) {
            Optional<DataLakeCategoryMaster> dataLakeCategoryMasterOptional = dataLakeCategoryMasterRepository.findById(dwSourceId);
            if (!dataLakeCategoryMasterOptional.isPresent()) {
                throw new CatsCustomException(new IllegalArgumentException("Data Lake not found"), HttpStatus.NOT_FOUND.toString(), "data.lake.not.found");
            }
            DataLakeMasterDTO dataLakeMasterDTO = new DataLakeMasterDTO();
            BeanUtils.copyProperties(dataLakeCategoryMasterOptional.get(), dataLakeMasterDTO);
            dataLakeMasterDTO.setName(dataLakeCategoryMasterOptional.get().getTitle());
            dataLakeMasterDTOList.add(dataLakeMasterDTO);
        }
        ruleTemplateEditDTO.setDwSource(dataLakeMasterDTOList);

        String SeverityId = ruleTemplateEntity.getSeverityId();
        Optional<RuleSeverityMaster> ruleSeverityMasterOptional = ruleSeverityMasterRepository.findById(SeverityId);
        if (!ruleSeverityMasterOptional.isPresent()) {
            throw new CatsCustomException(new IllegalArgumentException("Rule Severity not found"), HttpStatus.NOT_FOUND.toString(), "rule.severity.not.found");
        }

        RuleSeverityMaster ruleSeverityMaster = ruleSeverityMasterOptional.get();
        RuleSeverityMasterDTO ruleSeverityMasterDTO = mapper.map(ruleSeverityMaster, RuleSeverityMasterDTO.class);
        ruleTemplateEditDTO.setSeverity(ruleSeverityMasterDTO);

        String builderModeId = ruleTemplateEntity.getBuilderMode();
        Optional<BuilderModeEntity> builderModeEntityOptional = builderModeRepository.findById(builderModeId);
        if (!builderModeEntityOptional.isPresent()) {
            throw new CatsCustomException(new IllegalArgumentException("Rule Builder not found"), HttpStatus.NOT_FOUND.toString(), "rule.builder.not.found");
        }
        BuilderModeEntity builderModeEntity = builderModeEntityOptional.get();
        BuilderModeDTO builderModeDTO = mapper.map(builderModeEntity, BuilderModeDTO.class);
        ruleTemplateEditDTO.setBuilderMode(builderModeDTO);

        String actionConditionId = ruleTemplateEntity.getActionConditionId();
        if (actionConditionId != null) {
            Optional<AlarmThresholdConditionEntity> alarmThresholdConditionEntityOptional = alarmThresholdConditionRepository.findById(actionConditionId);
            if (!alarmThresholdConditionEntityOptional.isPresent()) {
                throw new CatsCustomException(new IllegalArgumentException("Rule Alarm Threshold not found"), HttpStatus.NOT_FOUND.toString(), "rule.alarm.threshold.not.found");
            }

            AlarmThresholdConditionEntity alarmThresholdConditionEntity = alarmThresholdConditionEntityOptional.get();
            AlarmThresholdConditionDTO alarmThresholdConditionDTO = mapper.map(alarmThresholdConditionEntity, AlarmThresholdConditionDTO.class);
            ruleTemplateEditDTO.setAlarmThresholdConditionEntity(alarmThresholdConditionDTO);
        }

        Optional<ResolutionModeMasterDataEntity> resolutionModeData = resolutionModeRepository.findById(ruleTemplateEntity.getResolutionMode());
        if (resolutionModeData.get() != null || !resolutionModeData.isEmpty()) {
            ResolutionModeMasterDataEntity resolutionModeMasterDataEntity = resolutionModeData.get();
            MasterDataDTO dataDTO = mapper.map(resolutionModeMasterDataEntity, MasterDataDTO.class);
            ruleTemplateEditDTO.setResolutionMode(dataDTO);
        }

        List<String> alarmActionIds = ruleTemplateEntity.getAlarmActionId();
        List<AlarmTypeMaster> alarmTypeMasters = alarmTypeMasterRepository.findAllByIdIn(alarmActionIds);
        List<MasterDataDTO> dataDTOs = alarmTypeMasters.stream().map(alarmTypeMaster -> mapper.map(alarmTypeMaster, MasterDataDTO.class)).toList();
        ruleTemplateEditDTO.setAlarmTypeMaster(dataDTOs);
        return new ResponseDTO(true, ruleTemplateEditDTO, null);
    }

    @Override
    public ResponseDTO getQueryPreviewData(RuleQueryDTO queryDTO) {
        Map<String, Object> finalResponse = new HashMap<>();
        List<String> pipelineIds = queryDTO.getPipelineIds();
        Map<String, Object> groupedData = new LinkedHashMap<>();
        SearchResponse searchResponse = null;
        long totalcount = 0;
        for (String pipelineId : pipelineIds) {
            List<Map<String, Object>> previewData = new ArrayList<>();
            Set<String> indexIds = new HashSet<>();

            WarehouseIndexSetEntity warehouseIndexSet = warehouseIndexSetRepository.findByPipelineId(pipelineId);
            Set<String> indices = new HashSet<>();
            for (Indices indicesEntity : warehouseIndexSet.getIndicesList()) {
                indices.add(indicesEntity.getIndexName());
            }
            indexIds.addAll(indices);

            ElasticSearchDTO searchQuery = new ElasticSearchDTO();
            ElasticSearchResponseDTO elasticSearchResponseDTO = queryDTO.getSearchQuery();

            List<com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO> elasticGroupDTO = mapToFilterGroup(elasticSearchResponseDTO);

            ObjectMapper objectMapper = new ObjectMapper();
            try {
                LOG.info(objectMapper.writeValueAsString(elasticGroupDTO));
            } catch (JsonProcessingException e) {

                e.printStackTrace();
            }
            searchQuery.setDateLakeIndexNames(indexIds);
            searchQuery.setDateWarehouseIndexNames(indexIds);
            searchQuery.setFilters(elasticGroupDTO);
            searchQuery.setPage(queryDTO.getPage());
            searchQuery.setSize(queryDTO.getSize());

            try {
                LOG.info(objectMapper.writeValueAsString(searchQuery));
            } catch (JsonProcessingException e) {

                e.printStackTrace();
            }
            searchResponse = elasticSearchService.search(searchQuery);

            if(searchResponse.getHits()!=null){
                TotalHits hit=searchResponse.getHits().getTotalHits();
                if(hit!=null)
                    totalcount+=hit.value;
            }

            for (SearchHit hits : searchResponse.getHits().getHits()) {
                previewData.add(hits.getSourceAsMap());
            }
            groupedData.put(pipelineId, previewData);
        }
        finalResponse.put(Constants.PIPELINE_INFO, groupedData);

        finalResponse.put(Constants.COUNT, totalcount);

        return new ResponseDTO(true, finalResponse, null);
    }


}
