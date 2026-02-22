package com.in2it.cats.adapter.serviceImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.AlarmThresholdConditionDTO;
import com.in2it.cats.adapter.dto.BuilderModeDTO;
import com.in2it.cats.adapter.dto.DataLakeMasterDTO;
import com.in2it.cats.adapter.dto.DataPipelinesDTO;
import com.in2it.cats.adapter.dto.ElasticSearchResponseDTO;
import com.in2it.cats.adapter.dto.MasterDataDTO;
import com.in2it.cats.adapter.dto.MetricCategoryDTO;
import com.in2it.cats.adapter.dto.MetricsDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.dto.RuleAlarmDTO;
import com.in2it.cats.adapter.dto.RuleSeverityMasterDTO;
import com.in2it.cats.adapter.dto.RuleTemplateEditDTO;
import com.in2it.cats.adapter.dto.RuleTypeDTO;
import com.in2it.cats.adapter.entity.DataPipelinesStructure;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.MetricCategoryStructure;
import com.in2it.cats.adapter.entity.MetricsStructure;
import com.in2it.cats.adapter.entity.RuleBuilderEntity;
import com.in2it.cats.adapter.entity.RuleTemplateEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.enums.ApplicationNameEnum;
import com.in2it.cats.adapter.enums.IndicesEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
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
import com.in2it.cats.adapter.repo.CustomApplicationInfoRepository;
import com.in2it.cats.adapter.repo.DataLakeCategoryMasterRepository;
import com.in2it.cats.adapter.repo.ResolutionModeRepository;
import com.in2it.cats.adapter.repo.RuleBuilderRepository;
import com.in2it.cats.adapter.repo.RuleSeverityMasterRepository;
import com.in2it.cats.adapter.repo.RuleTemplateRepository;
import com.in2it.cats.adapter.repo.RuleTypeRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.RulePostService;
import com.in2it.cats.adapter.service.ScdfIntegrationService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.workstation.elastic.module.enums.LogicalEnum;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO;
import com.in2it.cats.workstation.elastic.module.service.ElasticSearchService;

@Service
@RequiredArgsConstructor
public class RulePostServiceImpl implements RulePostService {
    private static final Logger LOG = LogManager.getLogger(RulePostServiceImpl.class);

    private final DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;

    private final BuilderModeRepository builderModeRepository;

    private final ResolutionModeRepository resolutionModeRepository;

    private final RuleTypeRepository ruleTypeRepository;

    private final WarehouseIndexSetRepository warehouseIndexSetRepository;

    private final AlarmTypeMasterRepository alarmTypeMasterRepository;

    private final AlarmThresholdConditionRepository alarmThresholdConditionRepository;

    private final RuleTemplateRepository ruleTemplateRepository;

    private final RuleBuilderRepository ruleBuilderRepository;

    private final RuleSeverityMasterRepository ruleSeverityMasterRepository;

    private final SequenceGeneratorConfig sequenceGeneratorConfig;

    private final ModelMapper mapper;

    private final ScdfIntegrationService scdfIntegrationService;

    private final CustomApplicationInfoRepository customApplicationInfoRepository;
    @Value("${spring.data.elasticsearch.cluster-nodes}")
    private String clusterNodes;
    @Value("${spring.data.elasticsearch.cluster-name}")
    private String clusterName;
    @Value("${spring.elasticsearch.username}")
    private String clusterUserName;
    @Value("${spring.elasticsearch.password}")
    private String clusterUserPassword;
    @Value("${spring.redis.host}")
    private String redisHost;
    @Value("${spring.redis.port}")
    private String redisPort;
    @Value("${elasticsearch.auth.enabled}")
    private boolean authEnabled;
    @Value("${security.encryption.key}")
    private String base64Key;

    @Override
    public ResponseDTO saveAlarm(RuleAlarmDTO ruleAlarmDTO, boolean isTemplate, String templateId) {
        if (isTemplate) {
            return saveTemplate(ruleAlarmDTO);
        } else {
            return saveRule(ruleAlarmDTO, templateId);
        }

    }

    public static List<com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO> mapToFilterGroup(ElasticSearchResponseDTO responseDTO) {
        if (responseDTO == null || responseDTO.getOuterConditions() == null) {
            return null;
        }
        List<com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO> topLevelGroups = new ArrayList<>();
        for (ElasticSearchResponseDTO.OuterCondition outer : responseDTO.getOuterConditions()) {
            com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO outerGroup = new com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO();

            if (outer.getOuterLogicalOperator() != null && !outer.getOuterLogicalOperator().isBlank()) {
                outerGroup.setLogical(LogicalEnum.valueOf(outer.getOuterLogicalOperator().toUpperCase()));
            } else {
                outerGroup.setLogical(LogicalEnum.OR);
            }

            List<com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO> innerGroups = new ArrayList<>();

            for (ElasticSearchResponseDTO.OuterCondition.InnerCondition inner : outer.getInnerCondition()) {
                com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterDTO filter = new com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterDTO();
                filter.setField(inner.getConditionType() + ":" + inner.getConditionName());
                filter.setValue(inner.getConditionValues() != null && !inner.getConditionValues().isEmpty() ? inner.getConditionValues() : null);
                boolean groupFound = false;
                for (com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO innerGroup : innerGroups) {
                    if (innerGroup.getLogical() == getLogicalEnumFromString(inner.getInnerLogicalOperator())) {
                        innerGroup.getFilters().add(filter);
                        groupFound = true;
                        break;
                    }
                }
                if (!groupFound) {
                    com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO innerGroup = new com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO();
                    innerGroup.setLogical(getLogicalEnumFromString(inner.getInnerLogicalOperator()));
                    innerGroup.setFilters(new ArrayList<>(List.of(filter)));
                    innerGroups.add(innerGroup);
                }
            }

            outerGroup.setGroups(innerGroups);
            topLevelGroups.add(outerGroup);
        }

        return topLevelGroups;
    }

    private static LogicalEnum getLogicalEnumFromString(String logicalOperator) {
        if (logicalOperator == null || logicalOperator.trim().isEmpty()) {
            return LogicalEnum.OR;
        }
        return LogicalEnum.valueOf(logicalOperator.toUpperCase());
    }

    private ResponseDTO saveTemplate(RuleAlarmDTO ruleAlarmDTO) {
        if (ruleAlarmDTO == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.DATA_CANNOT_BE_NULL), HttpStatus.BAD_REQUEST.toString(), "object.not.null");
        }
        if (ruleAlarmDTO.getActionDefinition().getResolutionMode() == null || ruleAlarmDTO.getActionDefinition().getResolutionMode().isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.PROVIDE_RESOLUTION_MODE), HttpStatus.BAD_REQUEST.toString(), "resolution.mode.mandatory");
        }
        Optional<RuleTemplateEntity> existingRuleTemplateEntity = ruleTemplateRepository.findByRuleName(ruleAlarmDTO.getAlarmRule().getRuleName());
        if (existingRuleTemplateEntity.isEmpty()) {
            RuleTemplateEntity templateEntity = new RuleTemplateEntity();
            BeanUtils.copyProperties(ruleAlarmDTO.getActionDefinition(), templateEntity);
            BeanUtils.copyProperties(ruleAlarmDTO.getAlarmRule(), templateEntity);
            BeanUtils.copyProperties(ruleAlarmDTO.getConditionDefinition(), templateEntity);
            List<MetricsStructure> metrics = new ArrayList<>();
            for (MetricsDTO metricDto : ruleAlarmDTO.getAlarmRule().getMetrics()) {
                MetricsStructure metricsStructure = new MetricsStructure();
                metricsStructure.setPipelineId(metricDto.getPipelineId());
                List<MetricCategoryStructure> categories = new ArrayList<>();
                for (MetricCategoryDTO metricCategory : metricDto.getMetricCategories()) {
                    MetricCategoryStructure categoryStructure = new MetricCategoryStructure();
                    categoryStructure.setMetricCategoryName(metricCategory.getMetricCategoryName());
                    categoryStructure.setMetricTypes(metricCategory.getMetricTypes());
                    categories.add(categoryStructure);

                }
                metricsStructure.setMetricCategories(categories);
                metrics.add(metricsStructure);
            }
            templateEntity.setMetrics(metrics);
            List<DataPipelinesStructure> pipelines = new ArrayList<>();
            for (DataPipelinesDTO pipelineDTO : ruleAlarmDTO.getAlarmRule().getPipelines()) {
                DataPipelinesStructure pipeline = new DataPipelinesStructure();
                BeanUtils.copyProperties(pipelineDTO, pipeline);
                pipelines.add(pipeline);
            }
            templateEntity.setPipelines(pipelines);

            templateEntity.setAuthor(Constants.TEMPLATE_AUTHOR);
            templateEntity.setCreatedAt(System.currentTimeMillis());
            templateEntity.setUpdatedAt(System.currentTimeMillis());
            templateEntity.setStatus(false);

            ElasticSearchResponseDTO elasticSearchResponseDTO = ruleAlarmDTO.getConditionDefinition().getConditions();
            List<com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO> elasticGroupDTO = mapToFilterGroup(elasticSearchResponseDTO);
            if (elasticGroupDTO == null) throw new RuntimeException("unable to process the condition");
            templateEntity.setInternalCondition(elasticGroupDTO);
            RuleTemplateEntity saveTemplate = ruleTemplateRepository.save(templateEntity);
            return new ResponseDTO(true, "Template Saved Successfully", null);
        } else {
            throw new CatsCustomException(new IllegalArgumentException(Constants.RULE_NAME_ALREADY_EXISTS), HttpStatus.BAD_REQUEST.toString(), "rule.name.already.exists");
        }

    }

    private ResponseDTO saveRule(RuleAlarmDTO ruleAlarmDTO, String templateId) {
        if (ruleAlarmDTO == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.DATA_CANNOT_BE_NULL), HttpStatus.BAD_REQUEST.toString(), "object.not.null");
        }
        if (ruleAlarmDTO.getActionDefinition().getResolutionMode() == null || ruleAlarmDTO.getActionDefinition().getResolutionMode().isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.PROVIDE_RESOLUTION_MODE), HttpStatus.BAD_REQUEST.toString(), "resolution.mode.mandatory");
        }
        if (templateId != null) {
            Optional<RuleTemplateEntity> savedTemplateOptional = ruleTemplateRepository.findById(templateId);
            savedTemplateOptional.get().setStatus(true);
            savedTemplateOptional.get().setUpdatedAt(System.currentTimeMillis());
            ruleTemplateRepository.save(savedTemplateOptional.get());
        }
        RuleBuilderEntity existingRuleBuilderEntity = ruleBuilderRepository.findByRuleName(ruleAlarmDTO.getAlarmRule().getRuleName());
        if (existingRuleBuilderEntity == null) {
            RuleBuilderEntity ruleBuilder = new RuleBuilderEntity();
            BeanUtils.copyProperties(ruleAlarmDTO.getActionDefinition(), ruleBuilder);
            BeanUtils.copyProperties(ruleAlarmDTO.getAlarmRule(), ruleBuilder);
            BeanUtils.copyProperties(ruleAlarmDTO.getConditionDefinition(), ruleBuilder);
            List<MetricsStructure> metrics = new ArrayList<>();
            for (MetricsDTO metricDto : ruleAlarmDTO.getAlarmRule().getMetrics()) {
                MetricsStructure metricsStructure = new MetricsStructure();
                metricsStructure.setPipelineId(metricDto.getPipelineId());
                List<MetricCategoryStructure> categories = new ArrayList<>();
                for (MetricCategoryDTO metricCategory : metricDto.getMetricCategories()) {
                    MetricCategoryStructure categoryStructure = new MetricCategoryStructure();
                    categoryStructure.setMetricCategoryName(metricCategory.getMetricCategoryName());
                    categoryStructure.setMetricTypes(metricCategory.getMetricTypes());
                    categories.add(categoryStructure);
                }
                metricsStructure.setMetricCategories(categories);
                metrics.add(metricsStructure);
            }
            ruleBuilder.setMetrics(metrics);

            List<DataPipelinesStructure> pipelines = new ArrayList<>();
            for (DataPipelinesDTO pipelineDTO : ruleAlarmDTO.getAlarmRule().getPipelines()) {
                DataPipelinesStructure pipeline = new DataPipelinesStructure();
                BeanUtils.copyProperties(pipelineDTO, pipeline);
                pipelines.add(pipeline);
            }
            ruleBuilder.setPipelines(pipelines);

            ruleBuilder.setTemplateId(templateId);
            ruleBuilder.setCreatedAt(System.currentTimeMillis());
            ruleBuilder.setUpdatedAt(System.currentTimeMillis());
            ruleBuilder.setStatus(true);
            ruleBuilder.setRuleId(sequenceGeneratorConfig.generateId(Constants.ELASTIC_SEQUENCE, "Rule", "rule", true));
            ElasticSearchResponseDTO elasticSearchResponseDTO = ruleAlarmDTO.getConditionDefinition().getConditions();
            List<com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO> elasticGroupDTO = mapToFilterGroup(elasticSearchResponseDTO);
            if (elasticGroupDTO == null) throw new RuntimeException("unable to process the condition");
            ruleBuilder.setInternalCondition(elasticGroupDTO);
            RuleBuilderEntity saveRule = ruleBuilderRepository.save(ruleBuilder);
            String taskDefinition = customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.RULE_BUILDER_ENGINE.getValue()).getRegisteredApplicationName();
            ResponseDTO responseDTO = null;
            try {
                responseDTO = scdfIntegrationService.createTask(saveRule.getRuleId(), taskDefinition, "");
            } catch (Exception e) {
                throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "core.srv.issue");
            }
            if (responseDTO.isSuccess()) {
                Map<String, String> taskProperties = getTaskProperties(saveRule, taskDefinition);
                try {
                    RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
                    retentionPolicyDTO.setWarehouseIndex(true);
                    ElasticIndexUtil.checkAndCreateIndex(IndicesEnum.ALARM_INFO.getValue(), IndicesEnum.ALARM_INFO.getValue(), retentionPolicyDTO);
                    ElasticIndexUtil.checkAndCreateIndex(IndicesEnum.INCIDENT_INFO.getValue(), IndicesEnum.INCIDENT_INFO.getValue(), retentionPolicyDTO);
                    ElasticIndexUtil.checkAndCreateIndex(IndicesEnum.INCIDENT_ALARM_MAP_INFO.getValue(), IndicesEnum.INCIDENT_ALARM_MAP_INFO.getValue(), retentionPolicyDTO);
                    ElasticIndexUtil.checkAndCreateIndex(IndicesEnum.SCHEDULED_TASK_INFO.getValue(), IndicesEnum.SCHEDULED_TASK_INFO.getValue(), retentionPolicyDTO);
                    scdfIntegrationService.launchTask(saveRule.getRuleId(), taskProperties, null);
                } catch (Exception e) {
                    throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "core.srv.issue");
                }
            }
            return new ResponseDTO(true, "Rule Saved Successfully", null);
        } else {
            throw new CatsCustomException(new IllegalArgumentException(Constants.RULE_NAME_ALREADY_EXISTS), HttpStatus.BAD_REQUEST.toString(), "rule.name.already.exists");
        }
    }

    private Map<String, String> getTaskProperties(RuleBuilderEntity savedRule, String customTaskName) {
        Map<String, String> taskProperties = new HashMap<>();
        taskProperties.put("spring.data.elasticsearch.cluster1.cluster-name", clusterName);
        taskProperties.put("spring.data.elasticsearch.cluster2.cluster-name", clusterName);
        taskProperties.put("spring.data.elasticsearch.cluster1.nodes", clusterNodes);
        taskProperties.put("spring.data.elasticsearch.cluster2.nodes", clusterNodes);
        taskProperties.put("spring.elasticsearch.cluster1.username", clusterUserName);
        taskProperties.put("spring.elasticsearch.cluster2.username", clusterUserName);
        taskProperties.put("spring.elasticsearch.cluster1.password", clusterUserPassword);
        taskProperties.put("spring.elasticsearch.cluster2.password", clusterUserPassword);
        taskProperties.put("elastic.destination.indexname", IndicesEnum.ALARM_INFO.getValue());
        taskProperties.put("rule.builder.logic.dto", getRuleBuilderLogic(savedRule));
        taskProperties.put("rule.builder.dto", getRuleBuilder(savedRule));
        taskProperties.put("spring.redis.host", redisHost);
        taskProperties.put("spring.redis.port", redisPort);
        taskProperties.put("elasticsearch.auth.enabled",authEnabled+"");
        taskProperties.put("security.encryption.key",base64Key);

        Map<String, String> finalTaskProperties = new HashMap<>();
        taskProperties.forEach((key, value) -> {
            finalTaskProperties.put("app." + customTaskName + "." + key, value);
        });

        return finalTaskProperties;
    }

    private String getRuleBuilderLogic(RuleBuilderEntity savedRule) {
        String ruleBuilderLogicDto = "";
        try {
            ElasticSearchDTO searchQuery = new ElasticSearchDTO();
            List<com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO> groups = (List<ElasticSearchFilterGroupDTO>) savedRule.getInternalCondition();

            List<DataPipelinesStructure> pipelines = savedRule.getPipelines();

            Set<String> wareHouseIndexNames = new HashSet<>();
            for (DataPipelinesStructure pipeLineInfo : pipelines) {
                List<WarehouseIndexSetEntity> wareHouseIndexList = warehouseIndexSetRepository.findByPipelineId(pipeLineInfo.getPipelineIds());
                for (WarehouseIndexSetEntity warehouseIndexInfo : wareHouseIndexList) {
                    Set<String> indices = new HashSet<>();
                    for (Indices indicesEntity : warehouseIndexInfo.getIndicesList()) {
                        indices.add(indicesEntity.getIndexName());
                    }
                    wareHouseIndexNames.addAll(indices);
                }
            }

            searchQuery.setDateLakeIndexNames(wareHouseIndexNames);
            searchQuery.setDateWarehouseIndexNames(wareHouseIndexNames);
            searchQuery.setFilters(groups);
            searchQuery.setPage(0);
            searchQuery.setSize(10000);
            ObjectMapper objectMapper = new ObjectMapper();
            ruleBuilderLogicDto = objectMapper.writeValueAsString(searchQuery);
            return ruleBuilderLogicDto;
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "rule.builder.logic.dto");
        }
    }

    private String getRuleBuilder(RuleBuilderEntity savedRule) {
        try {
            RuleTemplateEditDTO ruleTemplateEditDTO = new RuleTemplateEditDTO();

            BeanUtils.copyProperties(savedRule, ruleTemplateEditDTO);

            String ruleTypeId = savedRule.getRuleType();
            Optional<RuleTypeEntity> ruleTypeEntity = ruleTypeRepository.findById(ruleTypeId);
            if (!ruleTypeEntity.isPresent()) {
                throw new CatsCustomException(new IllegalArgumentException("Rule Type not found"), HttpStatus.NOT_FOUND.toString(), "rule.type.not.found");
            }
            RuleTypeEntity typeEntity = ruleTypeEntity.get();
            RuleTypeDTO ruleTypeDTO = mapper.map(typeEntity, RuleTypeDTO.class);
            ruleTemplateEditDTO.setRuleType(ruleTypeDTO);

            List<String> dwSourceIds = savedRule.getDwSourceIds();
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

            String SeverityId = savedRule.getSeverityId();
            Optional<RuleSeverityMaster> ruleSeverityMasterOptional = ruleSeverityMasterRepository.findById(SeverityId);
            if (!ruleSeverityMasterOptional.isPresent()) {
                throw new CatsCustomException(new IllegalArgumentException("Rule Severity not found"), HttpStatus.NOT_FOUND.toString(), "rule.severity.not.found");
            }

            RuleSeverityMaster ruleSeverityMaster = ruleSeverityMasterOptional.get();
            RuleSeverityMasterDTO ruleSeverityMasterDTO = mapper.map(ruleSeverityMaster, RuleSeverityMasterDTO.class);
            ruleTemplateEditDTO.setSeverity(ruleSeverityMasterDTO);

            String builderModeId = savedRule.getBuilderMode();
            Optional<BuilderModeEntity> builderModeEntityOptional = builderModeRepository.findById(builderModeId);
            if (!builderModeEntityOptional.isPresent()) {
                throw new CatsCustomException(new IllegalArgumentException("Rule Builder not found"), HttpStatus.NOT_FOUND.toString(), "rule.builder.not.found");
            }
            BuilderModeEntity builderModeEntity = builderModeEntityOptional.get();
            BuilderModeDTO builderModeDTO = mapper.map(builderModeEntity, BuilderModeDTO.class);
            ruleTemplateEditDTO.setBuilderMode(builderModeDTO);

            String actionConditionId = savedRule.getActionConditionId();
            if (actionConditionId != null) {
                Optional<AlarmThresholdConditionEntity> alarmThresholdConditionEntityOptional = alarmThresholdConditionRepository.findById(actionConditionId);
                if (!alarmThresholdConditionEntityOptional.isPresent()) {
                    throw new CatsCustomException(new IllegalArgumentException("Rule Alarm Threshold not found"), HttpStatus.NOT_FOUND.toString(), "rule.alarm.threshold.not.found");
                }

                AlarmThresholdConditionEntity alarmThresholdConditionEntity = alarmThresholdConditionEntityOptional.get();
                AlarmThresholdConditionDTO alarmThresholdConditionDTO = mapper.map(alarmThresholdConditionEntity, AlarmThresholdConditionDTO.class);
                ruleTemplateEditDTO.setAlarmThresholdConditionEntity(alarmThresholdConditionDTO);
            }

            Optional<ResolutionModeMasterDataEntity> resolutionModeData = resolutionModeRepository.findById(savedRule.getResolutionMode());
            if (resolutionModeData.get() != null || !resolutionModeData.isEmpty()) {
                ResolutionModeMasterDataEntity resolutionModeMasterDataEntity = resolutionModeData.get();
                MasterDataDTO dataDTO = mapper.map(resolutionModeMasterDataEntity, MasterDataDTO.class);
                ruleTemplateEditDTO.setResolutionMode(dataDTO);
            }

            List<String> alarmActionIds = savedRule.getAlarmActionId();
            List<AlarmTypeMaster> alarmTypeMasters = alarmTypeMasterRepository.findAllByIdIn(alarmActionIds);
            List<MasterDataDTO> dataDTOs = alarmTypeMasters.stream().map(alarmTypeMaster -> mapper.map(alarmTypeMaster, MasterDataDTO.class)).toList();
            ruleTemplateEditDTO.setAlarmTypeMaster(dataDTOs);
            String ruleBuilderDto = null;

            ObjectMapper objectMapper = new ObjectMapper();
            ruleBuilderDto = objectMapper.writeValueAsString(ruleTemplateEditDTO);
            return ruleBuilderDto;
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "rule.builder.dto");
        }
    }


}
