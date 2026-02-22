package com.in2it.cats.adapter.v2.serviceImpl;


import static com.in2it.cats.adapter.config.LocatDateAndTimeUtils.localDateAndTime_10;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.in2it.cats.adapter.v2.dto.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AlertServiceConstants;
import com.in2it.cats.adapter.dto.AlertFilterDTO;
import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ActionAlertEntity;
import com.in2it.cats.adapter.master.entity.InegrationToolEntity;
import com.in2it.cats.adapter.master.entity.IntegrationMasterEntity;
import com.in2it.cats.adapter.master.entity.TimeUnitEntity;
import com.in2it.cats.adapter.repo.v2.ActionAlertRepository;
import com.in2it.cats.adapter.repo.v2.AlertDefinitionRepository;
import com.in2it.cats.adapter.repo.v2.EventClassificationRepository;
import com.in2it.cats.adapter.repo.v2.InegrationToolRepository;
import com.in2it.cats.adapter.repo.v2.IntegrationInfoRepository;
import com.in2it.cats.adapter.repo.v2.IntegrationMasterRepository;
import com.in2it.cats.adapter.repo.v2.TimeUnitRepository;
import com.in2it.cats.adapter.serviceImpl.TaskServiceImpl;
import com.in2it.cats.adapter.v2.entity.AlertDefinitionEntity;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity;
import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity;
import com.in2it.cats.adapter.v2.service.AlertService;

@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {


    private final AlertDefinitionRepository alertDefinitionRepository;

    private final EventClassificationRepository eventClassificationRepository;

    

	private final ActionAlertRepository actionAlertRepository;


	private final InegrationToolRepository inegrationToolRepository;

    private final MongoTemplate mongoTemplate;

	private final ModelMapper modelMapper;

    private final TimeUnitRepository timeUnitRepository;

    private final IntegrationMasterRepository integrationMasterRepository;

    private final IntegrationInfoRepository integrationInfoRepository;

    private final TaskServiceImpl taskServiceImpl;

    /**
     * These method is to get the value of filter in alert
     *
     * @param headerKey
     * @param searchValue
     * @return
     */
    @Override
    public ResponseDTO filterComponentByKey(String headerKey, String searchValue) {
        Criteria criteria = Criteria.where(AlertServiceConstants.IS_DELETED).is(false);

        if (searchValue != null && !searchValue.trim().isEmpty()) {
            Criteria searchCriteria = new Criteria().orOperator(
                    Criteria.where(AlertServiceConstants.EVENT_CLASSIFICATION_NAME).regex(searchValue, AlertServiceConstants.IGNORE_CASE),
                    Criteria.where(AlertServiceConstants.EVENT_CLASSIFICATION_ID).regex(searchValue, AlertServiceConstants.IGNORE_CASE),
                    Criteria.where(AlertServiceConstants.ORIGIN).regex(searchValue, AlertServiceConstants.IGNORE_CASE),
                    Criteria.where(AlertServiceConstants.EVENT_CLASSIFICATION_TAGGING_CATEGORY).regex(searchValue, AlertServiceConstants.IGNORE_CASE),
                    Criteria.where(AlertServiceConstants.EVENT_CLASSIFICATION_TAGGING_LOW_LEVEL_CATEGORY).regex(searchValue, AlertServiceConstants.IGNORE_CASE),
                    Criteria.where(AlertServiceConstants.EVENT_CLASSIFICATION_TAGGING_ASSOCIATED_SUB_CATEGORY).regex(searchValue, AlertServiceConstants.IGNORE_CASE),
                    Criteria.where(AlertServiceConstants.EVENT_CLASSIFICATION_TAGGING_GROUP_BY).regex(searchValue, AlertServiceConstants.IGNORE_CASE)
            );
            criteria = new Criteria().andOperator(Criteria.where(AlertServiceConstants.IS_DELETED).is(false), searchCriteria);
        }

        Query query = new Query(criteria);
        List<EventClassificationEntity> entities = mongoTemplate.find(query, EventClassificationEntity.class);
        long total = mongoTemplate.count(query, EventClassificationEntity.class);
        Set<Object> keyValuesSet = new LinkedHashSet<>();
        for (EventClassificationEntity entity : entities) {
            EventClassificationEntity.EventClassificationTagging tagging = entity.getEventClassificationTagging();
            switch (headerKey) {
                case AlertServiceConstants.EVENT_ID -> addIfNotNull(keyValuesSet, entity.getEventClassificationId());
                case AlertServiceConstants.EVENT_CLASSIFICATION_NAME_WITH_SPACE -> addIfNotNull(keyValuesSet, entity.getEventClassificationName());
                case AlertServiceConstants.ORIGIN_CAPITALIZE -> addIfNotNull(keyValuesSet, entity.getOrigin());
                case AlertServiceConstants.SCHEMA_CAPITALIZE -> {
                    if (entity.getSchemaName() != null) {
                        entity.getSchemaName().stream()
                                .filter(EventClassificationEntity.SchemaName::isFlag)
                                .map(EventClassificationEntity.SchemaName::getSchema)
                                .filter(Objects::nonNull)
                                .map(String::trim)
                                .forEach(schema -> addIfNotNull(keyValuesSet, schema));
                    }
                }
                case AlertServiceConstants.GROUP_BY -> addIfNotNull(keyValuesSet, tagging != null ? tagging.getGroupBy() : null);
                case AlertServiceConstants.CATEGORY_CAPITALIZE -> addIfNotNull(keyValuesSet, tagging != null ? tagging.getCategory() : null);
                case AlertServiceConstants.LOW_LEVEL_CATEGORY -> addIfNotNull(keyValuesSet, tagging != null ? tagging.getLowlevelCategory() : null);
                case AlertServiceConstants.ASSOCIATED_SUB_CATEGORY -> addIfNotNull(keyValuesSet, tagging != null ? tagging.getAssociatedSubCategory() : null);
                case AlertServiceConstants.CREATED_DATE -> addIfNotNull(keyValuesSet, localDateAndTime_10(entity.getCreatedOn()));
                case AlertServiceConstants.LAST_UPDATED -> addIfNotNull(keyValuesSet, localDateAndTime_10(entity.getUpdatedOn()));
                default -> {}
            }
        }
        if (keyValuesSet.stream().allMatch(obj -> obj instanceof List<?>)) {
            Set<?> flattened = keyValuesSet.stream()
                .flatMap(obj -> ((List<?>) obj).stream())
                .collect(Collectors.toSet());

            keyValuesSet.clear();
            keyValuesSet.addAll(flattened);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put(AlertServiceConstants.FINAL_DATA, new ArrayList<>(keyValuesSet));
        response.put(Constants.TOTAL_COUNT, keyValuesSet.size());
        return new ResponseDTO(true, response, null);
    }

    private void addIfNotNull(Set<Object> set, Object value) {
        if (value != null) {
            set.add(value);
        }
    }



    /**
     * These method is use to get all key of filter in alert
     *
     * @return
     */
    @Override
    public ResponseDTO getAvailableFilterKeysWithCounts() {
        Criteria criteria = Criteria.where(AlertServiceConstants.IS_DELETED).is(false);
        Query query = new Query(criteria);
        List<EventClassificationEntity> entities = mongoTemplate.find(query, EventClassificationEntity.class);

        Map<String, Set<String>> keyValueSet = new LinkedHashMap<>();
        for (EventClassificationEntity entity : entities) {
            EventClassificationEntity.EventClassificationTagging tagging = entity.getEventClassificationTagging();
            keyValueSet.computeIfAbsent(AlertServiceConstants.EVENT_ID, k -> new HashSet<>()).add(String.valueOf(entity.getEventClassificationId()));
            keyValueSet.computeIfAbsent(AlertServiceConstants.EVENT_CLASSIFICATION_NAME_WITH_SPACE, k -> new HashSet<>()).add(String.valueOf(entity.getEventClassificationName()));
            keyValueSet.computeIfAbsent(AlertServiceConstants.ORIGIN_CAPITALIZE, k -> new HashSet<>()).add(String.valueOf(entity.getOrigin()));
            if (entity.getSchemaName() != null) {
                entity.getSchemaName().stream().filter(EventClassificationEntity.SchemaName::isFlag).map(EventClassificationEntity.SchemaName::getSchema).forEach(schema -> keyValueSet.computeIfAbsent(AlertServiceConstants.SCHEMA_CAPITALIZE, k -> new HashSet<>()).add(String.valueOf(schema)));
            }
            keyValueSet.computeIfAbsent(AlertServiceConstants.GROUP_BY, k -> new HashSet<>()).add(tagging != null && tagging.getGroupBy() != null ? tagging.getGroupBy() : "null");
            keyValueSet.computeIfAbsent(AlertServiceConstants.CATEGORY_CAPITALIZE, k -> new HashSet<>()).add(tagging != null && tagging.getCategory() != null ? String.valueOf(tagging.getCategory()) : "null");
            keyValueSet.computeIfAbsent(AlertServiceConstants.LOW_LEVEL_CATEGORY, k -> new HashSet<>()).add(tagging != null && tagging.getLowlevelCategory() != null ? String.valueOf(tagging.getLowlevelCategory()) : "null");
            keyValueSet.computeIfAbsent(AlertServiceConstants.ASSOCIATED_SUB_CATEGORY, k -> new HashSet<>()).add(tagging != null && tagging.getAssociatedSubCategory() != null ? String.valueOf(tagging.getAssociatedSubCategory()) : "null");
            keyValueSet.computeIfAbsent(AlertServiceConstants.CREATED_DATE, k -> new HashSet<>()).add(localDateAndTime_10(entity.getCreatedOn()));
            keyValueSet.computeIfAbsent(AlertServiceConstants.LAST_UPDATED, k -> new HashSet<>()).add(localDateAndTime_10(entity.getUpdatedOn()));
        }

        Map<String, Integer> keyCountMap = keyValueSet.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().size(), (a, b) -> b, LinkedHashMap::new));
        return new ResponseDTO(true, keyCountMap, null);
    }

    @Override
    public ResponseDTO saveAlertDefinition(AlertDefinitionDTO alertDefinitionDTO) {
        AlertDefinitionEntity alertDefinitionEntity = null;
        String alertType = AlertServiceConstants.IMMEDIATE;
        if (alertDefinitionDTO.getAlertConfiguration() != null && alertDefinitionDTO.getAlertConfiguration().getAlertWaitTime() != null && alertDefinitionDTO.getAlertConfiguration().getAlertWaitTime() > 0) {
            alertType = AlertServiceConstants.SCHEDULED;
        }

        if (alertDefinitionDTO.getId() != null) {
            Optional<AlertDefinitionEntity> alertDefinition = alertDefinitionRepository.findById(alertDefinitionDTO.getId());
            if (alertDefinition.isPresent()) {
                AlertDefinitionEntity alertDefinitionData = alertDefinition.get();
                String previousAlertName = alertDefinitionData.getAlertName();

                if(alertDefinitionData.getAlertConfiguration().isAlertStatus() && alertDefinitionData.getStatus().equalsIgnoreCase(AlertServiceConstants.ENABLE)) {
                    try {
                        taskServiceImpl.destroyTask(previousAlertName);
                        taskServiceImpl.unschedule(previousAlertName+AlertServiceConstants.DASH_SCHEDULE);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                LocalDateTime createdOn = alertDefinitionData.getCreatedOn();
                alertDefinitionData = modelMapper.map(alertDefinitionDTO, AlertDefinitionEntity.class);
                alertDefinitionData.setCreatedOn(createdOn);
                alertDefinitionData.setUpdatedOn(LocalDateTime.now());
                alertDefinitionData.setAlertType(alertType);
                if (alertDefinitionDTO.getAlertClearLogic() != null) alertDefinitionData.setStatus(alertDefinitionDTO.isDraft()?AlertServiceConstants.DRAFT:AlertServiceConstants.ENABLE);
                alertDefinitionEntity = alertDefinitionRepository.save(alertDefinitionData);
            }
        } else {
            alertDefinitionEntity = modelMapper.map(alertDefinitionDTO, AlertDefinitionEntity.class);
            ResponseDTO responseDTO = checkUniqueAlertName(alertDefinitionEntity.getAlertName());
            Map<String, Object> data = (HashMap<String, Object>)responseDTO.getData();
            if((boolean)data.get(AlertServiceConstants.IS_EXISTS)){
                throw new CatsCustomException(new IllegalArgumentException(AlertServiceConstants.EVENT_NAME_ALREADY_EXIST), HttpStatus.CONFLICT.toString(), AlertServiceConstants.EVENT_NAME_ERROR);
            }
            alertDefinitionEntity.setStatus(alertDefinitionDTO.isDraft()?AlertServiceConstants.DRAFT:AlertServiceConstants.ENABLE);
            alertDefinitionEntity.setCreatedOn(LocalDateTime.now());
            alertDefinitionEntity.setUpdatedOn(LocalDateTime.now());
            alertDefinitionEntity.setAlertType(alertType);
            alertDefinitionEntity = alertDefinitionRepository.save(alertDefinitionEntity);

        }

        if(alertDefinitionEntity!=null && alertDefinitionEntity.getAlertConfiguration().isAlertStatus() && alertDefinitionEntity.getStatus().equalsIgnoreCase(AlertServiceConstants.ENABLE)) {
            try {
                taskServiceImpl.createTask(alertDefinitionEntity.getId(),alertDefinitionEntity.getAlertName());
                taskServiceImpl.launchTask(alertDefinitionEntity.getId(),alertDefinitionEntity.getAlertName());
                taskServiceImpl.scheduleTask(alertDefinitionEntity.getId(),alertDefinitionEntity.getAlertName());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        return new ResponseDTO(true, alertDefinitionEntity, null);

    }


    /**
     * This method is to get all event classifcation
     * @param alertFilterDTO
     * @return
     */
    @Override
    public ResponseDTO getEventClassificationList(AlertFilterDTO alertFilterDTO) {
        Criteria criteria = Criteria.where(AlertServiceConstants.IS_DELETED).is(false);
        List<Criteria> filterCriteriaList = new ArrayList<>();
        if (alertFilterDTO.getEvenId() != null && !alertFilterDTO.getEvenId().isEmpty()) {
            filterCriteriaList.add(Criteria.where(AlertServiceConstants.EVENT_CLASSIFICATION_ID_CAMELCASE).in(alertFilterDTO.getEvenId()));
        }
        if (alertFilterDTO.getEventClassificationName() != null && !alertFilterDTO.getEventClassificationName().isEmpty()) {
            filterCriteriaList.add(Criteria.where(AlertServiceConstants.EVENT_CLASSIFICATION_NAME_CAMELCASE).in(alertFilterDTO.getEventClassificationName()));
        }
        if (alertFilterDTO.getOrigin() != null && !alertFilterDTO.getOrigin().isEmpty()) {
            filterCriteriaList.add(Criteria.where(AlertServiceConstants.ORIGIN).in(alertFilterDTO.getOrigin()));
        }
        if (alertFilterDTO.getSchema() != null && !alertFilterDTO.getSchema().isEmpty()) {
            filterCriteriaList.add(Criteria.where(AlertServiceConstants.SCHEMA_NAME_SCHEMA).in(alertFilterDTO.getSchema()));
        }
        if (alertFilterDTO.getGroupBy() != null && !alertFilterDTO.getGroupBy().isEmpty()) {
            filterCriteriaList.add(Criteria.where("eventClassificationTagging.groupBy").in(alertFilterDTO.getGroupBy()));
        }
        if (alertFilterDTO.getCategory() != null && !alertFilterDTO.getCategory().isEmpty()) {
            filterCriteriaList.add(Criteria.where("eventClassificationTagging.category").in(alertFilterDTO.getCategory()));
        }
        if (alertFilterDTO.getLowLevelCategory() != null && !alertFilterDTO.getLowLevelCategory().isEmpty()) {
            filterCriteriaList.add(Criteria.where("eventClassificationTagging.lowlevelCategory").in(alertFilterDTO.getLowLevelCategory()));
        }
        if (alertFilterDTO.getAssociateSubCategory() != null && !alertFilterDTO.getAssociateSubCategory().isEmpty()) {
            filterCriteriaList.add(Criteria.where("eventClassificationTagging.associatedSubCategory").in(alertFilterDTO.getAssociateSubCategory()));
        }
        if (alertFilterDTO.getCreatedData() != null && !alertFilterDTO.getCreatedData().isEmpty()) {
            List<Criteria> dateCriteria = new ArrayList<>();
            for (String range : alertFilterDTO.getCreatedData()) {
                Date[] dates = parseDateRange(range);
                if (dates != null) {
                    dateCriteria.add(Criteria.where("createdOn").gte(dates[0]).lte(dates[1]));
                }
            }
            if (!dateCriteria.isEmpty()) {
                filterCriteriaList.add(new Criteria().orOperator(dateCriteria.toArray(new Criteria[0])));
            }
        }
        if (alertFilterDTO.getLastUpdated() != null && !alertFilterDTO.getLastUpdated().isEmpty()) {
            List<Criteria> dateCriteria = new ArrayList<>();
            for (String range : alertFilterDTO.getLastUpdated()) {
                Date[] dates = parseDateRange(range);
                if (dates != null) {
                    dateCriteria.add(Criteria.where("updatedOn").gte(dates[0]).lte(dates[1]));
                }
            }
            if (!dateCriteria.isEmpty()) {
                filterCriteriaList.add(new Criteria().orOperator(dateCriteria.toArray(new Criteria[0])));
            }
        }
        if (!filterCriteriaList.isEmpty()) {
            criteria = new Criteria().andOperator(criteria, new Criteria().andOperator(filterCriteriaList.toArray(new Criteria[0])));
        }
        if (alertFilterDTO.getSearchValue() != null && !alertFilterDTO.getSearchValue().trim().isEmpty()) {
            Criteria searchCriteria = new Criteria().orOperator(
                    Criteria.where("eventClassificationName").regex(alertFilterDTO.getSearchValue(), "i"),
                    Criteria.where("eventClassificationId").regex(alertFilterDTO.getSearchValue(), "i"),
                    Criteria.where("origin").regex(alertFilterDTO.getSearchValue(), "i"),
                    Criteria.where("eventClassificationTagging.category").regex(alertFilterDTO.getSearchValue(), "i"),
                    Criteria.where("eventClassificationTagging.lowlevelCategory").regex(alertFilterDTO.getSearchValue(), "i"),
                    Criteria.where("eventClassificationTagging.associatedSubCategory").regex(alertFilterDTO.getSearchValue(), "i"),
                    Criteria.where("eventClassificationTagging.groupBy").regex(alertFilterDTO.getSearchValue(), "i")
            );
            criteria = new Criteria().andOperator(criteria, searchCriteria);
        }
        Query query = new Query(criteria)
                .with(Sort.by(Sort.Direction.DESC, "created_on"))
                .skip((long) alertFilterDTO.getPage() * alertFilterDTO.getSize()).limit(alertFilterDTO.getSize());
        Query countQuery = new Query(criteria);
        long total = mongoTemplate.count(countQuery, EventClassificationEntity.class);
//        long total = mongoTemplate.count(query, EventClassificationEntity.class);
        List<EventClassificationEntity> result = mongoTemplate.find(query, EventClassificationEntity.class);
        List<Map<String, Object>> formattedList = result.stream().map(entity -> {
            Map<String, Object> map = new HashMap<>();
            map.put("eventClassificationId", entity.getEventClassificationId());
            map.put("eventClassificationName", entity.getEventClassificationName());
            map.put("origin", entity.getOrigin());
            if (entity.getSchemaName() != null) {
                List<EventClassificationEntity.SchemaName> filteredSchemas =
                        entity.getSchemaName().stream()
                                .filter(EventClassificationEntity.SchemaName::isFlag)
                                .toList();
                map.put("schemaName", filteredSchemas);
            }
            map.put("eventClassificationTagging", entity.getEventClassificationTagging());
            map.put("techniques", entity.getTechniques());
            map.put("createdOn", localDateAndTime_10(entity.getCreatedOn()));
            map.put("updatedOn", localDateAndTime_10(entity.getUpdatedOn()));
            map.put("trigger",entity.isTrigger());
            map.put("id",entity.getId());
            map.put("eventEntityHeaders",entity.getBuilderMode().getEventEntityHeaders());
            map.put("eventEntityClearHeaders",entity.getEventClearCondition().getEventEntityHeaders() == null ? List.of():entity.getEventClearCondition().getEventEntityHeaders());
            return map;
        }).toList();
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("list", formattedList);
        responseMap.put(Constants.TOTAL_COUNT, total);

        return new ResponseDTO(true, responseMap, null);
    }



    private Date[] parseDateRange(String inputDate) {
        try {
            DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate localDate = LocalDate.parse(inputDate, inputFormatter);
            ZonedDateTime startOfDay = localDate.atStartOfDay(ZoneOffset.UTC);
            ZonedDateTime endOfDay = localDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).minusNanos(1);
            Date startDate = Date.from(startOfDay.toInstant());
            Date endDate = Date.from(endOfDay.toInstant());
            return new Date[]{startDate, endDate};
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public ResponseDTO checkUniqueAlertName(String alertName) {
        Optional<AlertDefinitionEntity> alertDefinition = alertDefinitionRepository.findByAlertName(alertName);
        Map<String, Object> response = new HashMap<>();
        if (alertDefinition.isPresent()) {
            response.put("isExists", true);
            response.put("message", "Alert already exists!");
        } else {
            response.put("isExists", false);
            response.put("message", "Alert doesn't exists!");
        }
        return new ResponseDTO(true, response, null);
    }

    /**
     * These method is to get the query and builder of event classification
     *
     * @param eventClassificationIdsDTO
     * @return
     */
    @Override
    public ResponseDTO getAlertClearLogic(EventClassificationIdsDTO eventClassificationIdsDTO) {
        List<String> ids = eventClassificationIdsDTO.getEventClassificationId();
        if (ids == null || ids.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("Event ID doesn't exist"), HttpStatus.NOT_FOUND.toString(), "event.id.error");
        }
        List<EventClassificationEntity> entities = eventClassificationRepository.findByEventClassificationIdIn(ids);
        List<AlertClearLogicDTO> results = entities.stream().map(EventClassificationEntity::getEventClearCondition).filter(Objects::nonNull).map(eventClearCondition -> new AlertClearLogicDTO(eventClearCondition.getSelectedBuilderMode(), eventClearCondition.getQuery())).toList();
        return new ResponseDTO(true, results.isEmpty() ? null : results, null);
    }

    /**
     * These method is mainly use to get the list of alert definitions
     *
     * @param page
     * @param size
     * @param searchValue
     * @return
     */
    @Override
    public ResponseDTO getAlertDefinition(int page, int size, String searchValue) {
        Pageable pageable = PageRequest.of(page, size,Sort.by(Sort.Direction.DESC, "createdOn"));
        Page<AlertDefinitionEntity> alertPage;

        if (searchValue != null && !searchValue.isEmpty()) {
            alertPage = alertDefinitionRepository.findByAlertNameContainingIgnoreCase(searchValue, pageable);
        } else {
            alertPage = alertDefinitionRepository.findAll(pageable);
        }

        List<AlertDefinitionEntity> alertList = alertPage.getContent();
        List<AlertSummaryDTO> alertSummaryList = new ArrayList<>();
        for (AlertDefinitionEntity alertDefinitionEntity : alertList) {
            AlertSummaryDTO alertSummaryDTO = new AlertSummaryDTO();
            alertSummaryDTO.setAlertName(alertDefinitionEntity.getAlertName());
            alertSummaryDTO.setAlertType(alertDefinitionEntity.getAlertType());
            alertSummaryDTO.setSource(alertDefinitionEntity.getSource());
            alertSummaryDTO.setStatus(alertDefinitionEntity.getStatus());
            alertSummaryDTO.setId(alertDefinitionEntity.getId());
            if (alertDefinitionEntity.getAlertActions() != null) {
                List<String> alertActions = alertDefinitionEntity.getAlertActions().stream().map(AlertDefinitionEntity.AlertAction::getAlertAction).toList();
                alertSummaryDTO.setAlertAction(alertActions);
            }
            AlertDefinitionEntity.AlertConfiguration config = alertDefinitionEntity.getAlertConfiguration();
            if (config != null) {
                alertSummaryDTO.setGroupBy(config.getGroupBy());
                alertSummaryDTO.setCategory(config.getCategory());
                alertSummaryDTO.setAssociatedSubCategory(config.getAssociatedSubCategory());
                alertSummaryDTO.setLowLevelCategory(config.getLowLevelCategory());
                alertSummaryDTO.setSeverity(config.getSeverity());
                alertSummaryDTO.setEventType(config.getEventType());
                StringBuilder waitTimeBuilder = new StringBuilder();
                if (config.getAlertWaitTime() != null) {
                    waitTimeBuilder.append(config.getAlertWaitTime());
                } else {
                    waitTimeBuilder.append(" ");
                }
                if (config.getTimeUnit() != null && !config.getTimeUnit().isEmpty()) {
                    if (waitTimeBuilder.length() > 0) waitTimeBuilder.append(" ");
                    waitTimeBuilder.append(config.getTimeUnit());
                } else {
                    waitTimeBuilder.append(" ");
                }
                alertSummaryDTO.setAlertWaitTime(waitTimeBuilder.length() > 0 ? waitTimeBuilder.toString() : " ");
            }
            alertSummaryDTO.setCreatedOn(localDateAndTime_10(alertDefinitionEntity.getCreatedOn()));
            alertSummaryList.add(alertSummaryDTO);
        }
        long totalElements = alertPage.getTotalElements();
        int totalPages = alertPage.getTotalPages();
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("alerts", alertSummaryList);
        responseMap.put(Constants.TOTAL_COUNT, totalElements);
        return new ResponseDTO(true, responseMap, null);
    }


	@Override
	public ResponseDTO getEventClassificationQuery(EventClassificationIdsDTO eventClassificationIdsDTO) {
		
		List<AlertQueryDTO> collect=new ArrayList<>();
		if( eventClassificationIdsDTO.getEventClassificationId()!=null && !eventClassificationIdsDTO.getEventClassificationId().isEmpty()) {
			 collect = eventClassificationIdsDTO.getEventClassificationId().stream()
				    .map(eventClassificationRepository::findByEventClassificationId) 
				    .flatMap(Optional::stream)
				    .filter(entity -> entity.getBuilderMode() != null) 
				    .map(entity -> new AlertQueryDTO(entity.getEventClassificationId(), entity.getBuilderMode().getQuery()))
				    .toList();
		
		}else {
			   throw new CatsCustomException(new IllegalArgumentException("alertQueryRequestDTO not to be null or empty"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
		}
		return new ResponseDTO(true, collect, null);
	}

    /**
     * This method return all action alert
     * @return
     */
	@Override
	public ResponseDTO getAllActionAlert() {
		List<ActionAlertEntity> actionAlert = actionAlertRepository.findAll();
		List<DropDownDataResponseDTO> collectIntegration = actionAlert.stream()
				.map(entity -> modelMapper.map(entity, DropDownDataResponseDTO.class)).toList();
		return new ResponseDTO(true, collectIntegration, null);
	}

    /**
     *  This method return all tool based on alert action
     * @param alertAction
     * @return
     */
	@Override
	public ResponseDTO getAllActionAlertTool(String alertAction) {
        if(alertAction==null || alertAction.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("alertAction not to be null or empty"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }
		List<InegrationToolEntity> allByAlertAction = inegrationToolRepository.findAllByAlertAction(alertAction);
		List<DropDownDataResponseDTO> collectIntegration = allByAlertAction.stream()
				.map(entity -> modelMapper.map(entity, DropDownDataResponseDTO.class)).toList();
		return new ResponseDTO(true, collectIntegration, null);
	
	}


	@Override
	public ResponseDTO timeUnitDropdown() {
		List<TimeUnitEntity> units = timeUnitRepository.findAll();
		List<TimeUnitDTO> unitDTOs = units.stream().map(unit -> new TimeUnitDTO(unit.getId(), unit.getUnit())).toList();
		return new ResponseDTO(true, unitDTOs, null);
	}

	@Override
	public ResponseDTO integrationDropdown(String workflowType, String tool){
		IntegrationMasterEntity integrationMasterEntity = integrationMasterRepository.findByIntegrationNameAndToolName(workflowType, tool).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(Constants.DATA_NOT_FOUND), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist"));
        List<String> integretions=new ArrayList<>();
        if(integrationMasterEntity.getIntegrationApi()!=null) {
            integretions = integrationMasterEntity.getIntegrationApi().stream().filter(integration -> integration.getIntegrationDescription() != null).map(api -> api.getIntegrationDescription()).toList();
        }
		return new ResponseDTO(true, integretions, null);
	}

	@Override
	public ResponseDTO workflowTypeDropdown(String tool) {
		List<IntegrationMasterEntity> integrationMasterEntitys =  integrationMasterRepository.findByToolName(tool);
		List<String> workflowTypes = integrationMasterEntitys.stream().map(integration -> integration.getIntegrationName()).toList();
		return new ResponseDTO(true, workflowTypes, null);
	}

	@Override
	public ResponseDTO integrationDropdownData(String integrationName, String schemaName) {
	
		List<IntegrationInfoEntity> integrationData = integrationInfoRepository.findBySelectedIntegrationAndSchemaName(integrationName, schemaName);
		List<Map<String, Object>> response = integrationData.stream().map(integrationInfp->{
		    Map<String,Object> integration=new HashMap<>();
		    integration.put("id", integrationInfp.getId());
		    integration.put("name", integrationInfp.getName());
		    return integration;
		}).toList();
		
		 return new ResponseDTO(true, response, null);
	}

    @Override
    public ResponseDTO getAlertById(String id) {
        AlertDefinitionEntity alert = alertDefinitionRepository.findById(id).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException("id does not exist "), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist"));
        alert.setCreatedOn(null);
        alert.setUpdatedOn(null);
        return new ResponseDTO(true,Map.of("alert_details", alert),null);
    }

    @Override
    public ResponseDTO getAllRunbookListBySchemaName(String schemaName) {
        List<IntegrationInfoEntity> integrationInfoEntities = integrationInfoRepository.findIdAndNameBySchemaName(schemaName);
        List<RunbooksNameDTO> allRunbooks = integrationInfoEntities.stream()
                .map(entity -> {
                    RunbooksNameDTO dto = new RunbooksNameDTO();
                    dto.setId(entity.getId());
                    dto.setName(entity.getName());
                    return dto;
                })
                .toList();
        return new ResponseDTO(true,allRunbooks,null);
    }

}
