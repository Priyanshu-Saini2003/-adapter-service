package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.apache.lucene.search.TotalHits;
import org.bson.Document;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.composite.CompositeAggregation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ElasticSearchResponseDTO;
import com.in2it.cats.adapter.dto.HeaderSuggestionDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RuleConditionDTO;
import com.in2it.cats.adapter.dto.RuleQueryDTO;
import com.in2it.cats.adapter.dto.RuleSeverityMasterDTO;
import com.in2it.cats.adapter.dto.RuleTypeDTO;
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
import com.in2it.cats.adapter.repo.ClassificationRepository;
import com.in2it.cats.adapter.repo.CustomApplicationInfoRepository;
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
import com.in2it.cats.adapter.service.ScdfIntegrationService;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchDTO;
import com.in2it.cats.workstation.elastic.module.service.ElasticSearchService;

@ExtendWith(MockitoExtension.class)
public class RuleServiceImplTest {

	@InjectMocks
	private RuleServiceImpl ruleService;

	@InjectMocks
	private RulePostServiceImpl rulePostService;

	@Mock
	DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;

	@Mock
	MappingOfIndexRepository mappingOfIndexRepository;

	@Mock
	PipelineRepository pipelineRepository;

	@Mock
	BuilderModeRepository builderModeRepository;

	@Mock
	RuleTypeRepository ruleTypeRepository;

	@Mock
	ClassificationRepository classificationRepository;

	@Mock
	NodeConfigurationRepository nodeConfigurationRepository;

	@Mock
	WarehouseIndexSetRepository warehouseIndexSetRepository;

	@Mock
	AlarmTypeMasterRepository alarmTypeMasterRepository;

	@Mock
	AlarmThresholdConditionRepository alarmThresholdConditionRepository;

	@Mock
	RestHighLevelClient restHighLevelClient;

	@Mock
	private RuleTemplateRepository ruleTemplateRepository;

	@Mock
	private RuleBuilderRepository ruleBuilderRepository;

	@Mock
	private RuleSeverityMasterRepository ruleSeverityMasterRepository;

	@Mock
	ModelMapper mapper;

	@Mock
	private ElasticSearchService elasticSearchService;

	@Mock
	private SequenceGeneratorConfig sequenceGeneratorConfig;
	@Mock
	private MongoTemplate mongoTemplate;

	@Mock
	private ResolutionModeRepository resolutionModeRepository;
	@Mock
	private CustomApplicationInfoRepository customApplicationInfoRepository;
	@Mock
	ScdfIntegrationService scdfIntegrationService;

	@Mock
	private SearchResponse searchResponse;
	@Mock
	private Aggregations aggregations;
	@Mock
	private CompositeAggregation compositeAggregation;

	@Test
	public void getAllDataLakeDropdownTest() {
		DataLakeCategoryMaster categoryMaster = new DataLakeCategoryMaster();
		List<DataLakeCategoryMaster> list = new ArrayList<>();
		categoryMaster.setCategory("abc");
		categoryMaster.setTitle("xyz");
		list.add(categoryMaster);
		when(dataLakeCategoryMasterRepository.findAll()).thenReturn(list);
		ResponseDTO allDataLakeDropdown = ruleService.getAllDataLakeDropdown();
		assertTrue(allDataLakeDropdown.isSuccess());
		assertNotNull(allDataLakeDropdown.getData());
		assertTrue(allDataLakeDropdown.getData() instanceof List);
	}

	@Test
	public void testPipelineIdsWithDataLakEmptyInput() {
		List<String> emptyDataLakeIds = new ArrayList<>();
		ResponseDTO response = ruleService.pipelineIdsWithDataLak(emptyDataLakeIds);
		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
		assertTrue(response.getData() instanceof List);
		List<?> result = (List<?>) response.getData();
		assertTrue(result.isEmpty());
		assertNull(response.getErrorInfo());
	}

	@Test
	public void testPipelineIdsWithDataLakForMultipleDataLakeIds() {
		List<String> dataLakeIds = Arrays.asList("dataLake1", "dataLake2");

		MappingOfIndexEntity mapping1 = new MappingOfIndexEntity();
		mapping1.setDataLakeId("dataLake1");
		mapping1.setDataLakeTitle("DataLake 1");
		mapping1.setConnectionId("conn1");

		MappingOfIndexEntity mapping2 = new MappingOfIndexEntity();
		mapping2.setDataLakeId("dataLake2");
		mapping2.setDataLakeTitle("DataLake 2");
		mapping2.setConnectionId("conn2");

		PipelineEntity pipeline1 = new PipelineEntity();
		pipeline1.setPipelineId("pipeline1");

		PipelineEntity pipeline2 = new PipelineEntity();
		pipeline2.setPipelineId("pipeline2");

		when(mappingOfIndexRepository.findByDataLakeId("dataLake1")).thenReturn(Collections.singletonList(mapping1));
		when(pipelineRepository.findAllByConnectionId("conn1")).thenReturn(Collections.singletonList(pipeline1));
		ResponseDTO response = ruleService.pipelineIdsWithDataLak(dataLakeIds);
		assertTrue(response.isSuccess());
		List<Map<String, List<String>>> result = (List<Map<String, List<String>>>) response.getData();
		assertEquals(2, result.size());

		Map<String, List<String>> dataLake1Result = result.get(0);
		assertEquals(1, dataLake1Result.size());
		assertTrue(dataLake1Result.containsKey("DataLake 1"));
	}

	@Test
	public void shouldReturnMultipleBuilderModesWhenExistInRepository() {
		BuilderModeEntity builderModes = new BuilderModeEntity();
		builderModes.setId("1");
		builderModes.setName("Mode1");

		when(builderModeRepository.findAll()).thenReturn(List.of(builderModes));
		ResponseDTO response = ruleService.getAllBuilderMode();

		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
		assertNull(response.getErrorInfo());
	}

	@Test
	public void isUniqueRuleName() {
		when(ruleBuilderRepository.existsByRuleName("test")).thenReturn(false);
		when(ruleTemplateRepository.existsByRuleName("test")).thenReturn(false);
		ruleService.isUniqueRuleName("test");
		when(ruleBuilderRepository.existsByRuleName("test")).thenReturn(true);
		ruleService.isUniqueRuleName("test");
	}

	@Test
	void getAllRuleTypes_shouldHandleComplexRuleTypeEntities() {
		RuleTypeEntity complexEntity1 = new RuleTypeEntity();
		complexEntity1.setId("1");
		complexEntity1.setRuleType("Complex Rule 1");
		List<RuleTypeEntity> complexEntities = Arrays.asList(complexEntity1);
		when(ruleTypeRepository.findAll()).thenReturn(complexEntities);
		RuleTypeDTO expectedDto1 = new RuleTypeDTO();
		expectedDto1.setId("1");
		expectedDto1.setRuleType("Complex Rule 1");
		when(mapper.map(complexEntity1, RuleTypeDTO.class)).thenReturn(expectedDto1);
		ResponseDTO result = ruleService.getAllRuleTypes();
		assertTrue(result.isSuccess());
		assertNotNull(result.getData());
		assertTrue(result.getData() instanceof List);
		List<RuleTypeDTO> resultDtos = (List<RuleTypeDTO>) result.getData();
		assertEquals(1, resultDtos.size());
		assertEquals(expectedDto1.getId(), resultDtos.get(0).getId());
		assertEquals(expectedDto1.getRuleType(), resultDtos.get(0).getRuleType());
	}

	@Test
	public void testGetAllRuleTypes_EmptyList() {
		when(ruleTypeRepository.findAll()).thenReturn(Collections.emptyList());
		ResponseDTO response = ruleService.getAllRuleTypes();
		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
		assertTrue(((List<?>) response.getData()).isEmpty());
		assertNull(response.getErrorInfo());
	}

	@Test
	void getResolutionModes_ShouldReturnAllResolutionModes() {

		ResolutionModeMasterDataEntity resolutionModeMasterDataEntity = new ResolutionModeMasterDataEntity();
		resolutionModeMasterDataEntity.setId("SampleId");
		resolutionModeMasterDataEntity.setName("SampleName");

		List<ResolutionModeMasterDataEntity> mockList = List.of(resolutionModeMasterDataEntity);

		when(resolutionModeRepository.findAll()).thenReturn(mockList);

		ResponseDTO response = ruleService.getResolutionModes();

		assertTrue(response.isSuccess());
		assertEquals(mockList, response.getData());
		assertNull(response.getErrorInfo());

	}

	@Test
	public void testGetAlarmRules() {
		int pageNumber = 0;
		int pageSize = 10;
		String ruleName = "TestRule";

		RuleBuilderEntity ruleBuilderEntity = new RuleBuilderEntity();
		ruleBuilderEntity.setId("1");
		ruleBuilderEntity.setRuleName(ruleName);
		ruleBuilderEntity.setUpdatedAt(0);
		ruleBuilderEntity.setSeverityId("severity1");
		ruleBuilderEntity.setDwSourceIds(Arrays.asList("source1"));
		ruleBuilderEntity.setPipelines(Arrays.asList(new DataPipelinesStructure()));
		ruleBuilderEntity.setRuleType("ruleType1");
		ruleBuilderEntity.setStatus(true);
		MetricsStructure metricsStructure = new MetricsStructure();
		metricsStructure.setPipelineId("pipeline-1");

		MetricCategoryStructure metricCategoryStructure = new MetricCategoryStructure();
		metricCategoryStructure.setMetricCategoryName("category-1");
		metricCategoryStructure.setMetricTypes(Arrays.asList("metric-1", "metric-2"));

		metricsStructure.setMetricCategories(Arrays.asList(metricCategoryStructure));
		ruleBuilderEntity.setMetrics(Arrays.asList(metricsStructure));

		DataPipelinesStructure dataPipelinesStructure = new DataPipelinesStructure();
		dataPipelinesStructure.setSourceId("source-1");
		dataPipelinesStructure.setPipelineIds(Arrays.asList("pipeline-1", "pipeline-2"));

		ruleBuilderEntity.setPipelines(Arrays.asList(dataPipelinesStructure));

		ruleBuilderEntity.setDwSourceIds(Arrays.asList("source-1", "source-2"));

		List<RuleBuilderEntity> resultList = Collections.singletonList(ruleBuilderEntity);

		AggregationResults<RuleBuilderEntity> aggregationResults = mock(AggregationResults.class);
		when(aggregationResults.getMappedResults()).thenReturn(resultList);

		when(mongoTemplate.aggregate(any(Aggregation.class), eq(RuleBuilderEntity.class), eq(RuleBuilderEntity.class)))
				.thenReturn(aggregationResults);

		Document countDocument = new Document();
		countDocument.put("total", 1L);
		AggregationResults<Document> countAggregationResults = mock(AggregationResults.class);
		when(countAggregationResults.getUniqueMappedResult()).thenReturn(countDocument);

		when(mongoTemplate.aggregate(any(Aggregation.class), eq(RuleBuilderEntity.class), eq(Document.class)))
				.thenReturn(countAggregationResults);
		DataLakeCategoryMaster dataLakeCategoryMaster = mock(DataLakeCategoryMaster.class);

		when(dataLakeCategoryMasterRepository.findById(any(String.class)))
				.thenReturn(Optional.of(dataLakeCategoryMaster));
		when(ruleSeverityMasterRepository.findById("severity1")).thenReturn(Optional.of(new RuleSeverityMaster()));
		when(dataLakeCategoryMasterRepository.findById("source1"))
				.thenReturn(Optional.of(new DataLakeCategoryMaster()));
		when(ruleTypeRepository.findById("ruleType1")).thenReturn(Optional.of(new RuleTypeEntity("id", "rule_type")));

		ResponseDTO responseDTO = ruleService.getAlarmRules(pageNumber, pageSize, ruleName);

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());
		ruleName = "!!!InvalidRuleName!!!";

		responseDTO = ruleService.getAlarmRules(pageNumber, pageSize, ruleName);

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());

		ruleName = null;

		responseDTO = ruleService.getAlarmRules(pageNumber, pageSize, ruleName);

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());
		lenient().when(dataLakeCategoryMasterRepository.findById("source1"))
				.thenReturn(Optional.of(new DataLakeCategoryMaster()));
		lenient().when(ruleSeverityMasterRepository.findById("severity1"))
				.thenReturn(Optional.of(new RuleSeverityMaster()));
		lenient().when(ruleTypeRepository.findById("ruleType1"))
				.thenReturn(Optional.of(new RuleTypeEntity("id", "rule_type")));
	}

	@Test
	public void testGetAlarmTemplates() {
		int pageNumber = 0;
		int pageSize = 10;
		String ruleName = "TestRule";

		RuleTemplateEntity ruleTemplateEntity = new RuleTemplateEntity();
		ruleTemplateEntity.setId("1");
		ruleTemplateEntity.setRuleName(ruleName);
		ruleTemplateEntity.setUpdatedAt(0);
		ruleTemplateEntity.setSeverityId("severity1");
		ruleTemplateEntity.setDwSourceIds(Arrays.asList("source1"));
		ruleTemplateEntity.setPipelines(Arrays.asList(new DataPipelinesStructure()));
		ruleTemplateEntity.setRuleType("ruleType1");
		ruleTemplateEntity.setStatus(true);
		MetricsStructure metricsStructure = new MetricsStructure();
		metricsStructure.setPipelineId("pipeline-1");

		MetricCategoryStructure metricCategoryStructure = new MetricCategoryStructure();
		metricCategoryStructure.setMetricCategoryName("category-1");
		metricCategoryStructure.setMetricTypes(Arrays.asList("metric-1", "metric-2"));

		metricsStructure.setMetricCategories(Arrays.asList(metricCategoryStructure));
		ruleTemplateEntity.setMetrics(Arrays.asList(metricsStructure));

		DataPipelinesStructure dataPipelinesStructure = new DataPipelinesStructure();
		dataPipelinesStructure.setSourceId("source-1");
		dataPipelinesStructure.setPipelineIds(Arrays.asList("pipeline-1", "pipeline-2"));

		ruleTemplateEntity.setPipelines(Arrays.asList(dataPipelinesStructure));

		ruleTemplateEntity.setDwSourceIds(Arrays.asList("source-1", "source-2"));

		List<RuleTemplateEntity> resultList = Collections.singletonList(ruleTemplateEntity);

		AggregationResults<RuleTemplateEntity> aggregationResults = mock(AggregationResults.class);
		when(aggregationResults.getMappedResults()).thenReturn(resultList);

		when(mongoTemplate.aggregate(any(Aggregation.class), eq(RuleTemplateEntity.class),
				eq(RuleTemplateEntity.class))).thenReturn(aggregationResults);

		Document countDocument = new Document();
		countDocument.put("total", 1L);
		AggregationResults<Document> countAggregationResults = mock(AggregationResults.class);
		when(countAggregationResults.getUniqueMappedResult()).thenReturn(countDocument);

		when(mongoTemplate.aggregate(any(Aggregation.class), eq(RuleTemplateEntity.class), eq(Document.class)))
				.thenReturn(countAggregationResults);
		DataLakeCategoryMaster dataLakeCategoryMaster = mock(DataLakeCategoryMaster.class);

		when(dataLakeCategoryMasterRepository.findById(any(String.class)))
				.thenReturn(Optional.of(dataLakeCategoryMaster));
		when(ruleSeverityMasterRepository.findById("severity1")).thenReturn(Optional.of(new RuleSeverityMaster()));
		when(dataLakeCategoryMasterRepository.findById("source1"))
				.thenReturn(Optional.of(new DataLakeCategoryMaster()));
		when(ruleTypeRepository.findById("ruleType1")).thenReturn(Optional.of(new RuleTypeEntity("id", "rule_type")));

		ResponseDTO responseDTO = ruleService.getAlarmTemplates(pageNumber, pageSize, ruleName);

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());
		ruleName = "!!!InvalidRuleName!!!";

		responseDTO = ruleService.getAlarmTemplates(pageNumber, pageSize, ruleName);

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());

		ruleName = null;

		responseDTO = ruleService.getAlarmTemplates(pageNumber, pageSize, ruleName);

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());
		lenient().when(dataLakeCategoryMasterRepository.findById("source1"))
				.thenReturn(Optional.of(new DataLakeCategoryMaster()));
		lenient().when(ruleSeverityMasterRepository.findById("severity1"))
				.thenReturn(Optional.of(new RuleSeverityMaster()));
		lenient().when(ruleTypeRepository.findById("ruleType1"))
				.thenReturn(Optional.of(new RuleTypeEntity("id", "rule_type")));

	}

	@Test
	public void testGetAlarmThresholdCondition() {
		AlarmThresholdConditionEntity alarmThresholdConditionEntity = new AlarmThresholdConditionEntity();
		alarmThresholdConditionEntity.setId("1");
		alarmThresholdConditionEntity.setName("TEST123");
		List<AlarmThresholdConditionEntity> alarmThresholdConditionEntityList = new ArrayList<>();
		alarmThresholdConditionEntityList.add(alarmThresholdConditionEntity);
		when(alarmThresholdConditionRepository.findAll()).thenReturn(alarmThresholdConditionEntityList);
		ResponseDTO expectedResponse = new ResponseDTO(true, alarmThresholdConditionEntityList, null);
		ResponseDTO actualResponse = ruleService.getAlarmThresholdCondition();
		assertTrue(actualResponse.isSuccess());
		assertEquals(expectedResponse, actualResponse);
	}

	@Test
	public void testGetRuleTemplateData() {
		String templateID = "67c055252bf97c4406ce2bdd";
		RuleTemplateEntity ruleTemplateEntity = new RuleTemplateEntity();
		ruleTemplateEntity.setId("67c055252bf97c4406ce2bdd");
		ruleTemplateEntity.setRuleType("67b2ca593265a24815a7aff2");
		ruleTemplateEntity.setRuleName("Test 123");
		List<MetricsStructure> metricsStructureList = new ArrayList<>();
		MetricsStructure metricsStructure = new MetricsStructure();
		metricsStructure.setPipelineId("PIP_RUL_0805");
		List<MetricCategoryStructure> metricCategoryStructureList = new ArrayList<>();
		MetricCategoryStructure metricCategoryStructure = new MetricCategoryStructure();
		metricCategoryStructure.setMetricCategoryName("category_1");
		List<String> SetMetricTypesList = new ArrayList<>();
		SetMetricTypesList.add("type_1");
		metricCategoryStructure.setMetricTypes(SetMetricTypesList);
		metricCategoryStructureList.add(metricCategoryStructure);
		metricsStructureList.add(metricsStructure);
		metricsStructure.setMetricCategories(metricCategoryStructureList);
		ruleTemplateEntity.setMetrics(metricsStructureList);
		List<String> DwSourceIds = new ArrayList<>();
		DwSourceIds.add("6757eb1e13d1d99562ec908f");
		ruleTemplateEntity.setDwSourceIds(DwSourceIds);
		List<DataPipelinesStructure> dataPipelinesStructureList = new ArrayList<>();
		DataPipelinesStructure dataPipelinesStructure = new DataPipelinesStructure();
		dataPipelinesStructure.setSourceId("6757eb1e13d1d99562ec908f");
		List<String> pipelines = new ArrayList<>();
		pipelines.add("PIP_RUL_0805");
		dataPipelinesStructure.setPipelineIds(pipelines);
		dataPipelinesStructureList.add(dataPipelinesStructure);
		ruleTemplateEntity.setPipelines(dataPipelinesStructureList);
		ruleTemplateEntity.setStatus(false);
		ruleTemplateEntity.setSeverityId("67b2ce88af89f5863a8f7621");
		ruleTemplateEntity.setDescription("this is description");
		ruleTemplateEntity.setBuilderMode("67b3134513fd3eaa05378700");
		ruleTemplateEntity.setConditions(
				"When the event name or description contains 'link status' OR When the event name or payload contains 'error'");
		ruleTemplateEntity.setRunQueryEvery(2L);
		ruleTemplateEntity.setRunQueryEveryFormat("Minute");
		ruleTemplateEntity.setSearchWithinLast(10L);
		ruleTemplateEntity.setSearchWithinLastFormat("Day");
		ruleTemplateEntity.setStartRunning("Automatically");
		ruleTemplateEntity.setTime(1739971326965L);
		ruleTemplateEntity.setActionConditionId("67b5d84027e4d910d63c74a7");
		ruleTemplateEntity.setResolutionMode("abc");
		ruleTemplateEntity.setValue(5);
		ruleTemplateEntity.setTriggerAnAlarmForEachEvent(true);
		List<String> alarmActionIds = new ArrayList<>();
		alarmActionIds.add("67b2d100af89f5863a8f7626");
		ruleTemplateEntity.setAlarmActionId(alarmActionIds);
		ruleTemplateEntity.setAuthor("iSense");
		ruleTemplateEntity.setCreatedAt(1740657957736L);
		ruleTemplateEntity.setUpdatedAt(1740657957736L);
		when(ruleTemplateRepository.findById(templateID)).thenReturn(Optional.of(ruleTemplateEntity));
		RuleTypeEntity ruleTypeEntity = new RuleTypeEntity();
		ruleTypeEntity.setId("123");
		ruleTypeEntity.setRuleType("TEST RULE TYPE");
		when(ruleTypeRepository.findById("67b2ca593265a24815a7aff2")).thenReturn(Optional.of(ruleTypeEntity));
		DataLakeCategoryMaster dataLakeCategoryMaster = new DataLakeCategoryMaster();
		dataLakeCategoryMaster.setTitle("Test");
		when(dataLakeCategoryMasterRepository.findById("6757eb1e13d1d99562ec908f"))
				.thenReturn(Optional.of(dataLakeCategoryMaster));
		RuleSeverityMaster ruleSeverityMaster = new RuleSeverityMaster();
		ruleSeverityMaster.setName("SEVERITY NAME");
		when(ruleSeverityMasterRepository.findById("67b2ce88af89f5863a8f7621"))
				.thenReturn(Optional.of(ruleSeverityMaster));
		BuilderModeEntity builderModeEntity = new BuilderModeEntity();
		when(builderModeRepository.findById("67b3134513fd3eaa05378700")).thenReturn(Optional.of(builderModeEntity));
		AlarmThresholdConditionEntity alarmThresholdConditionEntity = new AlarmThresholdConditionEntity();
		when(alarmThresholdConditionRepository.findById("67b5d84027e4d910d63c74a7"))
				.thenReturn(Optional.of(alarmThresholdConditionEntity));
		List<AlarmTypeMaster> alarmTypeMasters = new ArrayList<>();
		when(alarmTypeMasterRepository.findAllByIdIn(alarmActionIds)).thenReturn(alarmTypeMasters);
		when(resolutionModeRepository.findById("abc")).thenReturn(Optional.of(new ResolutionModeMasterDataEntity()));
		ResponseDTO actualResponse = ruleService.getRuleTemplateData(templateID);
		assertTrue(actualResponse.isSuccess());
		assertNull(actualResponse.getErrorInfo());
	}

	@Test
	public void testGetRuleTemplateData_shouldThrowException() {
		String templateId = "67c055252bf97c4406ce2bdd";
		RuleTemplateEntity ruleTemplateEntity = new RuleTemplateEntity();
		ruleTemplateEntity.setId("67c055252bf97c4406ce2bdd");

		when(ruleTemplateRepository.findById(templateId)).thenReturn(Optional.empty());
		CatsCustomException exception = assertThrows(CatsCustomException.class,
				() -> ruleService.getRuleTemplateData(templateId));
		assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
	}

	@Test
	void testGetAllMetrices() {
		List<String> pipelineids = List.of("SamplePipelineId1", "SamplePipelineId2");
		ResponseDTO response = ruleService.getAllMetrices(pipelineids);
		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
		assertNull(response.getErrorInfo());
	}

	@Test
	void testGetClassificationHeaders() {
		List<String> pipelineIds = List.of("SamplePipelineId1", "SamplePipelineId2");
		NodeConfigurationDataEntity nodeConfigurationDataEntity = new NodeConfigurationDataEntity();
		nodeConfigurationDataEntity.setPipelineId("SamplePipelineId1");
		when(nodeConfigurationRepository.findByPipelineId("SamplePipelineId1"))
				.thenReturn(List.of(nodeConfigurationDataEntity));
		ResponseDTO response = ruleService.getClassificationHeaders(pipelineIds);

		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertTrue(response.getData() instanceof Set);
	}

	@Test
	void testGetRuleConditions() {
		RuleConditionDTO ruleConditionDTO = new RuleConditionDTO();
		ruleConditionDTO.setPipelineIds(List.of("SamplePipelineIs1", "SamplePipelineIs2"));
		ResponseDTO response = ruleService.getRuleConditions(ruleConditionDTO);
		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertTrue(response.getData() instanceof Map);
	}

	@Test
	void getHeaderSuggestion_whenIOException_thenThrowElasticCustomException() throws Exception {
		HeaderSuggestionDTO headerSuggestionDTO = new HeaderSuggestionDTO();
		headerSuggestionDTO.setPipelineId(List.of("SamplePipelineId"));
		headerSuggestionDTO.setHeaderName("SampleheaderName");

		WarehouseIndexSetEntity warehouseIndexSetEntity = new WarehouseIndexSetEntity();
		warehouseIndexSetEntity.setIndicesList(List.of());
		Mockito.when(warehouseIndexSetRepository.findByPipelineId(headerSuggestionDTO.getPipelineId()))
				.thenReturn(List.of(warehouseIndexSetEntity));

		Mockito.when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT)))
				.thenThrow(new IOException("ES down"));

		assertThrows(ElasticCustomException.class, () -> ruleService.getHeaderSuggestion(headerSuggestionDTO, 5));
	}

	@Test
	void getQueryPreviewData_success() {
		RuleQueryDTO queryDTO = new RuleQueryDTO();
		queryDTO.setPipelineIds(List.of("P1"));
		queryDTO.setPage(0);
		queryDTO.setSize(10);

		ElasticSearchResponseDTO esResp = new ElasticSearchResponseDTO();
		queryDTO.setSearchQuery(esResp);

		WarehouseIndexSetEntity set1 = new WarehouseIndexSetEntity();
		Indices indices = new Indices();
		indices.setIndexName("SampleIndexName");
		set1.setIndicesList(List.of(indices));

		when(warehouseIndexSetRepository.findByPipelineId("P1")).thenReturn(set1);

		SearchHit hitP1 = mock(SearchHit.class);
		when(hitP1.getSourceAsMap()).thenReturn(Map.of("name", "SampleName"));

		SearchHits searchHitsP1 = mock(SearchHits.class);
		when(searchHitsP1.getTotalHits()).thenReturn(new TotalHits(1, TotalHits.Relation.EQUAL_TO));
		when(searchHitsP1.getHits()).thenReturn(new SearchHit[] { hitP1 });

		SearchResponse responseP1 = mock(SearchResponse.class);
		when(responseP1.getHits()).thenReturn(searchHitsP1);

		when(elasticSearchService.search(any(ElasticSearchDTO.class))).thenReturn(responseP1);

		ResponseDTO responseDTO = ruleService.getQueryPreviewData(queryDTO);

		assertTrue(responseDTO.isSuccess());
	}
	
	@Test
	void testGetHeaderSuggestion_shouldCoverIndicesLoop() throws Exception {
		HeaderSuggestionDTO headerSuggestionDTO = new HeaderSuggestionDTO();
		headerSuggestionDTO.setPipelineId(List.of("SamplePipelineId"));
		headerSuggestionDTO.setHeaderName("SampleheaderName");

		WarehouseIndexSetEntity warehouseIndexSetEntity = new WarehouseIndexSetEntity();
		Indices indices = new Indices();
		indices.setIndexName("SampleIndexName");
		warehouseIndexSetEntity.setIndicesList(List.of(indices));
		Mockito.when(warehouseIndexSetRepository.findByPipelineId(headerSuggestionDTO.getPipelineId()))
				.thenReturn(List.of(warehouseIndexSetEntity));

		Mockito.when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT)))
				.thenThrow(new IOException("ES down"));

		assertThrows(ElasticCustomException.class, () -> ruleService.getHeaderSuggestion(headerSuggestionDTO, 5));
	}
	
	@Test
	void testGetHeaderSuggestion_shouldCoverSearchValueIfBranch() throws Exception {
	    HeaderSuggestionDTO headerSuggestionDTO = new HeaderSuggestionDTO();
	    headerSuggestionDTO.setPipelineId(List.of("Pipeline1"));
	    headerSuggestionDTO.setHeaderName("sampleField");
	    headerSuggestionDTO.setSearchValue("mySearchValue");

	    Indices index1 = new Indices();
	    index1.setIndexName("Index1");
	    WarehouseIndexSetEntity warehouseIndexSetEntity = new WarehouseIndexSetEntity();
	    warehouseIndexSetEntity.setIndicesList(List.of(index1));

	    Mockito.when(warehouseIndexSetRepository.findByPipelineId(headerSuggestionDTO.getPipelineId()))
	           .thenReturn(List.of(warehouseIndexSetEntity));

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    CompositeAggregation compositeAggregation = mock(CompositeAggregation.class);

	    Aggregations aggregations = mock(Aggregations.class);
	    when(aggregations.get(Constants.UNIQUE + headerSuggestionDTO.getHeaderName()))
	        .thenReturn(compositeAggregation);

	    when(searchResponse.getAggregations()).thenReturn(aggregations);
	    when(compositeAggregation.getBuckets()).thenReturn(List.of());

	    Mockito.when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT)))
	           .thenReturn(searchResponse);

	    ResponseDTO response = ruleService.getHeaderSuggestion(headerSuggestionDTO, 10);

	    assertTrue(response.isSuccess());
	    assertNotNull(response.getData());
	}


	@Test
	void testGetHeaderSuggestion_shouldCoverAfterKeyBranch() throws Exception {
	    HeaderSuggestionDTO headerSuggestionDTO = new HeaderSuggestionDTO();
	    headerSuggestionDTO.setPipelineId(List.of("Pipeline1"));
	    headerSuggestionDTO.setHeaderName("sampleField");
	    headerSuggestionDTO.setSearchValue("mySearchValue");
	    headerSuggestionDTO.setAfterKey("lastValue");
	    Indices index1 = new Indices();
	    index1.setIndexName("Index1");
	    WarehouseIndexSetEntity warehouseIndexSetEntity = new WarehouseIndexSetEntity();
	    warehouseIndexSetEntity.setIndicesList(List.of(index1));
	    Mockito.when(warehouseIndexSetRepository.findByPipelineId(headerSuggestionDTO.getPipelineId()))
	           .thenReturn(List.of(warehouseIndexSetEntity));
	    SearchResponse searchResponse = mock(SearchResponse.class);
	    CompositeAggregation compositeAggregation = mock(CompositeAggregation.class);
	    Aggregations aggregations = mock(Aggregations.class);
	    when(aggregations.get(Constants.UNIQUE + headerSuggestionDTO.getHeaderName()))
	        .thenReturn(compositeAggregation);
	    when(searchResponse.getAggregations()).thenReturn(aggregations);
	    when(compositeAggregation.getBuckets()).thenReturn(List.of());
	    Mockito.when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT)))
	           .thenReturn(searchResponse);

	    ResponseDTO response = ruleService.getHeaderSuggestion(headerSuggestionDTO, 10);
	    assertTrue(response.isSuccess());
	    assertNotNull(response.getData());
	}

	@Test
	void testGetHeaderSuggestion_shouldCoverBucketIterationAndKeyValue() throws Exception {

	    HeaderSuggestionDTO headerSuggestionDTO = new HeaderSuggestionDTO();
	    headerSuggestionDTO.setPipelineId(List.of("Pipeline1"));
	    headerSuggestionDTO.setHeaderName("sampleField");
	    headerSuggestionDTO.setSearchValue("test");
	    headerSuggestionDTO.setAfterKey("afterKeyValue");

	    Indices indices = new Indices();
	    indices.setIndexName("test_index");

	    WarehouseIndexSetEntity warehouseIndexSetEntity = new WarehouseIndexSetEntity();
	    warehouseIndexSetEntity.setIndicesList(List.of(indices));

	    when(warehouseIndexSetRepository.findByPipelineId(headerSuggestionDTO.getPipelineId()))
	            .thenReturn(List.of(warehouseIndexSetEntity));

	    CompositeAggregation.Bucket bucket = mock(CompositeAggregation.Bucket.class);

	    Map<String, Object> bucketKey = new HashMap<>();
	    bucketKey.put(Constants.UNIQUE + "sampleField", "VALUE_1");
	    when(bucket.getKey()).thenReturn(bucketKey);

	    CompositeAggregation compositeAggregation = mock(CompositeAggregation.class);

	    when(compositeAggregation.getBuckets())
	            .thenAnswer(invocation -> List.of(bucket));

	    Aggregations aggregations = mock(Aggregations.class);
	    when(aggregations.get(Constants.UNIQUE + "sampleField"))
	            .thenReturn(compositeAggregation);

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getAggregations()).thenReturn(aggregations);

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    ResponseDTO response = ruleService.getHeaderSuggestion(headerSuggestionDTO, 10);

	    assertTrue(response.isSuccess());

	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    List<String> values = (List<String>) data.get(Constants.HEADERS_VALUES);

	    assertEquals(1, values.size());
	    assertEquals("VALUE_1", values.get(0));
	}
	
	@Test
	void testGetAlarmRules_whenRuleNameHasOnlySpecialCharacters_shouldReturnEmptyResponse() {
	    int pageNumber = 0;
	    int pageSize = 10;
	    String ruleName = "@@@###$$$";
	    ResponseDTO response = ruleService.getAlarmRules(pageNumber, pageSize, ruleName);
	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    assertEquals(0, data.get(Constants.COUNT));
	    assertEquals(Collections.emptyList(), data.get(Constants.FILTER_DATA));
	}

	@Test
	void testGetAlarmRules_whenRuleTypeNotFound_shouldThrowCatsCustomException() {
	    int pageNumber = 0;
	    int pageSize = 10;
	    String ruleName = "ValidRule";

	    RuleBuilderEntity ruleBuilder = new RuleBuilderEntity();
	    ruleBuilder.setId("1");
	    ruleBuilder.setRuleName(ruleName);
	    ruleBuilder.setUpdatedAt(System.currentTimeMillis());
	    ruleBuilder.setSeverityId("severity1");
	    ruleBuilder.setRuleType("missingRuleType");
	    ruleBuilder.setStatus(true);

	    DataPipelinesStructure pipeline = new DataPipelinesStructure();
	    pipeline.setPipelineIds(List.of("P1"));
	    ruleBuilder.setPipelines(List.of(pipeline));

	    ruleBuilder.setDwSourceIds(List.of("source1"));

	    AggregationResults<RuleBuilderEntity> aggregationResults = mock(AggregationResults.class);
	    when(aggregationResults.getMappedResults()).thenReturn(List.of(ruleBuilder));

	    when(mongoTemplate.aggregate(any(Aggregation.class),
	            eq(RuleBuilderEntity.class),
	            eq(RuleBuilderEntity.class)))
	            .thenReturn(aggregationResults);

	    Document countDoc = new Document();
	    countDoc.put(Constants.TOTAL, 1L);

	    AggregationResults<Document> countResults =mock(AggregationResults.class);
	    when(countResults.getUniqueMappedResult()).thenReturn(countDoc);

	    when(mongoTemplate.aggregate(any(Aggregation.class),
	            eq(RuleBuilderEntity.class),
	            eq(Document.class)))
	            .thenReturn(countResults);

	    when(ruleSeverityMasterRepository.findById("severity1"))
	            .thenReturn(Optional.of(new RuleSeverityMaster()));

	    when(mapper.map(any(), eq(RuleSeverityMasterDTO.class)))
	            .thenReturn(new RuleSeverityMasterDTO());

	    when(dataLakeCategoryMasterRepository.findById("source1"))
	            .thenReturn(Optional.of(new DataLakeCategoryMaster()));

	    when(ruleTypeRepository.findById("missingRuleType")).thenReturn(Optional.empty());

	    CatsCustomException exception = assertThrows(
	            CatsCustomException.class,
	            () -> ruleService.getAlarmRules(pageNumber, pageSize, ruleName)
	    );

	    assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
	}
	
	@Test
	void testGetAlarmTemplates_whenRuleNameHasOnlySpecialCharacters_shouldReturnEmptyResponse() {
	    int pageNumber = 0;
	    int pageSize = 10;
	    String ruleName = "@@@###$$$";
	    ResponseDTO response = ruleService.getAlarmTemplates(pageNumber, pageSize, ruleName);
	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    assertEquals(0, data.get(Constants.COUNT));
	    assertEquals(Collections.emptyList(), data.get(Constants.FILTER_DATA));
	}
	
	@Test
	void testGetAlarmTemplates_whenRuleTypeNotFound_shouldThrowCatsCustomException() {
	    int pageNumber = 0;
	    int pageSize = 10;
	    String ruleName = "ValidRule";

	    RuleTemplateEntity ruleTemplate = new RuleTemplateEntity();
	    ruleTemplate.setId("1");
	    ruleTemplate.setRuleName(ruleName);
	    ruleTemplate.setUpdatedAt(System.currentTimeMillis());
	    ruleTemplate.setSeverityId("severity1");
	    ruleTemplate.setRuleType("missingRuleType");
	    ruleTemplate.setStatus(true);
	    ruleTemplate.setAuthor("tester");

	    DataPipelinesStructure pipeline = new DataPipelinesStructure();
	    pipeline.setPipelineIds(List.of("P1"));
	    ruleTemplate.setPipelines(List.of(pipeline));

	    ruleTemplate.setDwSourceIds(List.of("source1"));

	    AggregationResults<RuleTemplateEntity> aggregationResults = mock(AggregationResults.class);
	    when(aggregationResults.getMappedResults()).thenReturn(List.of(ruleTemplate));

	    when(mongoTemplate.aggregate(any(Aggregation.class),
	            eq(RuleTemplateEntity.class),
	            eq(RuleTemplateEntity.class)))
	            .thenReturn(aggregationResults);

	    Document countDoc = new Document();
	    countDoc.put(Constants.TOTAL, 1L);

	    AggregationResults<Document> countResults = mock(AggregationResults.class);
	    when(countResults.getUniqueMappedResult()).thenReturn(countDoc);

	    when(mongoTemplate.aggregate(any(Aggregation.class),
	            eq(RuleTemplateEntity.class),
	            eq(Document.class)))
	            .thenReturn(countResults);

	    when(ruleSeverityMasterRepository.findById("severity1"))
	            .thenReturn(Optional.of(new RuleSeverityMaster()));

	    when(mapper.map(any(), eq(RuleSeverityMasterDTO.class)))
	            .thenReturn(new RuleSeverityMasterDTO());

	    when(dataLakeCategoryMasterRepository.findById("source1"))
	            .thenReturn(Optional.of(new DataLakeCategoryMaster()));

	    when(ruleTypeRepository.findById("missingRuleType"))
	            .thenReturn(Optional.empty());

	    CatsCustomException exception = assertThrows(
	            CatsCustomException.class,
	            () -> ruleService.getAlarmTemplates(pageNumber, pageSize, ruleName)
	    );
	    assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
	}
	
	@Test
	void testGetRuleTemplateData_whenRuleTypeNotFound_shouldThrowCatsCustomException() {
	    String templateId = "template123";
	    RuleTemplateEntity ruleTemplate = new RuleTemplateEntity();
	    ruleTemplate.setId(templateId);
	    ruleTemplate.setRuleType("missingRuleType");
	    ruleTemplate.setSeverityId("severity1");
	    ruleTemplate.setBuilderMode("builder1");
	    ruleTemplate.setResolutionMode("resolution1");
	    ruleTemplate.setAlarmActionId(List.of("action1"));
	    ruleTemplate.setDwSourceIds(List.of("dw1"));
	    ruleTemplate.setMetrics(List.of());
	    ruleTemplate.setPipelines(List.of());
	    ruleTemplate.setConditionsForPreview(null);
	    ruleTemplate.setActionConditionId(null);

	    when(ruleTemplateRepository.findById(templateId))
	            .thenReturn(Optional.of(ruleTemplate));

	    CatsCustomException exception = assertThrows(
	            CatsCustomException.class,
	            () -> ruleService.getRuleTemplateData(templateId)
	    );
	    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
	}
	
	@Test
	void testGetRuleTemplateData_whenDataLakeNotFound_shouldThrowCatsCustomException() {
	    String templateId = "template123";
	    String missingDwSourceId = "missing-dw";

	    RuleTemplateEntity ruleTemplate = new RuleTemplateEntity();
	    ruleTemplate.setId(templateId);
	    ruleTemplate.setRuleType("ruleType1");
	    ruleTemplate.setSeverityId("severity1");
	    ruleTemplate.setBuilderMode("builder1");
	    ruleTemplate.setResolutionMode("resolution1");
	    ruleTemplate.setAlarmActionId(List.of("action1"));
	    ruleTemplate.setDwSourceIds(List.of(missingDwSourceId));
	    ruleTemplate.setMetrics(List.of());
	    ruleTemplate.setPipelines(List.of());
	    ruleTemplate.setConditionsForPreview(null);
	    ruleTemplate.setActionConditionId(null);

	    when(ruleTemplateRepository.findById(templateId))
	            .thenReturn(Optional.of(ruleTemplate));

	    when(ruleTypeRepository.findById("ruleType1"))
	            .thenReturn(Optional.of(new RuleTypeEntity()));

	    CatsCustomException exception = assertThrows(
	            CatsCustomException.class,
	            () -> ruleService.getRuleTemplateData(templateId)
	    );

	    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
	}
	
	@Test
	void testGetRuleTemplateData_whenRuleSeverityNotFound_shouldThrowException() {
	    String templateId = "template-1";
	    RuleTemplateEntity ruleTemplate = new RuleTemplateEntity();
	    ruleTemplate.setId(templateId);
	    ruleTemplate.setRuleType("ruleType-1");
	    ruleTemplate.setSeverityId("severity-1");
	    ruleTemplate.setDwSourceIds(Collections.emptyList());
	    ruleTemplate.setMetrics(Collections.emptyList());
	    ruleTemplate.setPipelines(Collections.emptyList());
	    ruleTemplate.setAlarmActionId(Collections.emptyList());

	    ruleTemplate.setBuilderMode("builder-1");
	    ruleTemplate.setResolutionMode("resolution-1");
	    ruleTemplate.setActionConditionId(null);

	    when(ruleTemplateRepository.findById(templateId))
	            .thenReturn(Optional.of(ruleTemplate));
	    when(ruleTypeRepository.findById("ruleType-1"))
	            .thenReturn(Optional.of(new RuleTypeEntity()));
	    when(ruleSeverityMasterRepository.findById("severity-1"))
	            .thenReturn(Optional.empty());

	    CatsCustomException exception = assertThrows(
	            CatsCustomException.class,
	            () -> ruleService.getRuleTemplateData(templateId)
	    );

	    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
	    assertTrue(exception.getMessage().contains("Rule Severity not found"));
	}
	
	@Test
	void testGetRuleTemplateData_whenBuilderModeNotFound_shouldThrowException() {
	    String templateId = "template-1";

	    RuleTemplateEntity ruleTemplate = new RuleTemplateEntity();
	    ruleTemplate.setId(templateId);
	    ruleTemplate.setRuleType("ruleType-1");
	    ruleTemplate.setSeverityId("severity-1");
	    ruleTemplate.setBuilderMode("builder-1");

	    ruleTemplate.setMetrics(Collections.emptyList());
	    ruleTemplate.setPipelines(Collections.emptyList());
	    ruleTemplate.setDwSourceIds(Collections.emptyList());
	    ruleTemplate.setAlarmActionId(Collections.emptyList());

	    ruleTemplate.setActionConditionId(null);
	    ruleTemplate.setResolutionMode("resolution-1");

	    when(ruleTemplateRepository.findById(templateId))
	            .thenReturn(Optional.of(ruleTemplate));

	    when(ruleTypeRepository.findById("ruleType-1"))
	            .thenReturn(Optional.of(new RuleTypeEntity()));

	    when(ruleSeverityMasterRepository.findById("severity-1"))
	            .thenReturn(Optional.of(new RuleSeverityMaster()));

	    when(builderModeRepository.findById("builder-1"))
	            .thenReturn(Optional.empty());

	    CatsCustomException exception = assertThrows(
	            CatsCustomException.class,
	            () -> ruleService.getRuleTemplateData(templateId)
	    );

	    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
	    assertTrue(exception.getMessage().contains("Rule Builder not found"));
	}
	
	@Test
	void testGetRuleTemplateData_whenAlarmThresholdConditionNotFound_shouldThrowException() {
	    String templateId = "template-1";

	    RuleTemplateEntity ruleTemplate = new RuleTemplateEntity();
	    ruleTemplate.setId(templateId);
	    ruleTemplate.setRuleType("ruleType-1");
	    ruleTemplate.setSeverityId("severity-1");
	    ruleTemplate.setBuilderMode("builder-1");
	    ruleTemplate.setActionConditionId("alarm-threshold-1");

	    ruleTemplate.setMetrics(Collections.emptyList());
	    ruleTemplate.setPipelines(Collections.emptyList());
	    ruleTemplate.setDwSourceIds(Collections.emptyList());
	    ruleTemplate.setAlarmActionId(Collections.emptyList());

	    ruleTemplate.setResolutionMode("resolution-1");

	    when(ruleTemplateRepository.findById(templateId))
	            .thenReturn(Optional.of(ruleTemplate));

	    when(ruleTypeRepository.findById("ruleType-1"))
	            .thenReturn(Optional.of(new RuleTypeEntity()));

	    when(ruleSeverityMasterRepository.findById("severity-1"))
	            .thenReturn(Optional.of(new RuleSeverityMaster()));

	    when(builderModeRepository.findById("builder-1"))
	            .thenReturn(Optional.of(new BuilderModeEntity()));

	    when(alarmThresholdConditionRepository.findById("alarm-threshold-1"))
	            .thenReturn(Optional.empty());

	    CatsCustomException exception = assertThrows(
	            CatsCustomException.class,
	            () -> ruleService.getRuleTemplateData(templateId)
	    );

	    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
	    assertTrue(exception.getMessage().contains("Rule Alarm Threshold not found"));
	}
	
	@Test
	void testGetQueryPreviewData_shouldCoverJsonProcessingExceptionCatchBlocks() throws Exception {
	    RuleQueryDTO queryDTO = new RuleQueryDTO();
	    queryDTO.setPipelineIds(List.of("pipeline-1"));
	    queryDTO.setPage(0);
	    queryDTO.setSize(10);

	    ElasticSearchResponseDTO searchResponseDTO = new ElasticSearchResponseDTO();
	    queryDTO.setSearchQuery(searchResponseDTO);

	    Indices indices = new Indices();
	    indices.setIndexName("test_index");

	    WarehouseIndexSetEntity warehouseIndexSet = new WarehouseIndexSetEntity();
	    warehouseIndexSet.setIndicesList(List.of(indices));

	    when(warehouseIndexSetRepository.findByPipelineId("pipeline-1"))
	            .thenReturn(warehouseIndexSet);

	    SearchHit hit = mock(SearchHit.class);
	    when(hit.getSourceAsMap()).thenReturn(Map.of("key", "value"));

	    SearchHits searchHits = mock(SearchHits.class);
	    when(searchHits.getHits()).thenReturn(new SearchHit[]{hit});

	    TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
	    when(searchHits.getTotalHits()).thenReturn(totalHits);

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(searchHits);

	    when(elasticSearchService.search(any()))
	            .thenReturn(searchResponse);

	    try (MockedConstruction<ObjectMapper> mocked = Mockito.mockConstruction(
	            ObjectMapper.class,
	            (mock, context) -> {
	                when(mock.writeValueAsString(any()))
	                        .thenThrow(JsonProcessingException.class);
	            })) {

	        ResponseDTO response = ruleService.getQueryPreviewData(queryDTO);

	        assertTrue(response.isSuccess());

	        Map<String, Object> data = (Map<String, Object>) response.getData();
	        assertTrue(data.containsKey(Constants.PIPELINE_INFO));
	        assertEquals(1L, data.get(Constants.COUNT));
	    }
	}






}
