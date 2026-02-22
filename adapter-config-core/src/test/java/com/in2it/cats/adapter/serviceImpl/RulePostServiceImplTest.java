package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.dto.ActionDefinitionDTO;
import com.in2it.cats.adapter.dto.BuildYourAlarmRulesDTO;
import com.in2it.cats.adapter.dto.ConditionDefinitionDTO;
import com.in2it.cats.adapter.dto.DataPipelinesDTO;
import com.in2it.cats.adapter.dto.ElasticSearchResponseDTO;
import com.in2it.cats.adapter.dto.ElasticSearchResponseDTO.OuterCondition;
import com.in2it.cats.adapter.dto.ElasticSearchResponseDTO.OuterCondition.InnerCondition;
import com.in2it.cats.adapter.dto.MetricCategoryDTO;
import com.in2it.cats.adapter.dto.MetricsDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RuleAlarmDTO;
import com.in2it.cats.adapter.entity.DataPipelinesStructure;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.RuleBuilderEntity;
import com.in2it.cats.adapter.entity.RuleTemplateEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.AlarmThresholdConditionEntity;
import com.in2it.cats.adapter.master.entity.AlarmTypeMaster;
import com.in2it.cats.adapter.master.entity.BuilderModeEntity;
import com.in2it.cats.adapter.master.entity.CustomApplicationInfoEntity;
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
import com.in2it.cats.adapter.service.ScdfIntegrationService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.workstation.elastic.module.enums.LogicalEnum;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO;

@ExtendWith(MockitoExtension.class)
public class RulePostServiceImplTest {
	@InjectMocks
	private RulePostServiceImpl rulePostServiceImpl;
	@Mock
	private RuleTemplateRepository ruleTemplateRepository;
	@Mock
	private ResolutionModeRepository resolutionModeRepository;

	@Mock
	private RuleBuilderRepository ruleBuilderRepository;

	@Mock
	private ScdfIntegrationService scdfIntegrationService;

	@Mock
	private CustomApplicationInfoRepository customApplicationInfoRepository;
	@Mock
	private SequenceGeneratorConfig sequenceGeneratorConfig;
	@Mock
	private WarehouseIndexSetRepository warehouseIndexSetRepository;
	@Mock
	private RuleTypeRepository ruleTypeRepository;
	@Mock
	private ModelMapper mapper;
	@Mock
	private DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;
	@Mock
	private RuleSeverityMasterRepository ruleSeverityMasterRepository;
	@Mock
	private BuilderModeRepository builderModeRepository;
	@Mock
	private AlarmTypeMasterRepository alarmTypeMasterRepository;
	@Mock
	private AlarmThresholdConditionRepository alarmThresholdConditionRepository;
	
	@Test
	void testSaveAlarm() {
		RuleAlarmDTO alarmdto = new RuleAlarmDTO();

		BuildYourAlarmRulesDTO alarmRule = new BuildYourAlarmRulesDTO();
		alarmRule.setRuleName("TEST_RULE");
		DataPipelinesDTO dataPipelinesDTO = new DataPipelinesDTO();

		MetricsDTO metric = new MetricsDTO();
		metric.setPipelineId("pipeline1");
		
		MetricCategoryDTO metricCategoryDTO = new MetricCategoryDTO();
		metricCategoryDTO.setMetricCategoryName("SampleMetricCategoryName");
		metricCategoryDTO.setMetricTypes(List.of("SampleMetricType1","SampleMetricType2"));
		metric.setMetricCategories(List.of(metricCategoryDTO));

		alarmRule.setMetrics(List.of(metric));
		alarmRule.setDescription("someValue");
		alarmRule.setPipelines(List.of(dataPipelinesDTO));
		alarmdto.setAlarmRule(alarmRule);

		ActionDefinitionDTO actionDefinitionDTO = new ActionDefinitionDTO();
		actionDefinitionDTO.setResolutionMode("SOME_MODE");
		alarmdto.setActionDefinition(actionDefinitionDTO);

		ElasticSearchResponseDTO esResponse = new ElasticSearchResponseDTO();

		ElasticSearchResponseDTO.OuterCondition.InnerCondition inner = new ElasticSearchResponseDTO.OuterCondition.InnerCondition();
		inner.setConditionName("status");
		inner.setConditionType("equals");
		inner.setConditionValues("ACTIVE");
		inner.setInnerLogicalOperator("AND");

		ElasticSearchResponseDTO.OuterCondition outer = new ElasticSearchResponseDTO.OuterCondition();
		outer.setOuterLogicalOperator("AND");
		outer.setInnerCondition(List.of(inner));

		esResponse.setOuterConditions(List.of(outer));

		ConditionDefinitionDTO condDef = new ConditionDefinitionDTO();
		condDef.setConditions(esResponse);
		alarmdto.setConditionDefinition(condDef);
		
		lenient().when(ruleTemplateRepository.findByRuleName(any())).thenReturn(Optional.empty());

		ResponseDTO responseDTO = rulePostServiceImpl.saveAlarm(alarmdto, true, "wjebf");

		assertNotNull(responseDTO);
	}

	@Test
	void testSaveRule() {

		RuleAlarmDTO alarmdto = new RuleAlarmDTO();

		ActionDefinitionDTO action = new ActionDefinitionDTO();
		action.setResolutionMode("AUTO");
		alarmdto.setActionDefinition(action);

		BuildYourAlarmRulesDTO alarmRule = new BuildYourAlarmRulesDTO();
		alarmRule.setRuleName("SUPER_RULE");
		alarmRule.setDescription("desc");
		List<String> dwSourceIds = new ArrayList<>();
		dwSourceIds.add("source1");
		alarmRule.setDwSourceIds(dwSourceIds);
		MetricsDTO metric = new MetricsDTO();
		metric.setPipelineId("p1");

		MetricCategoryDTO metricCategoryDTO = new MetricCategoryDTO();
		metricCategoryDTO.setMetricCategoryName("SampleMetricCategoryName");
		metricCategoryDTO.setMetricTypes(List.of("SampleMetricType1","SampleMetricType2"));
		metric.setMetricCategories(List.of(metricCategoryDTO));
		
		alarmRule.setMetrics(List.of(metric));
		alarmRule.setSeverityId("someSeverityId");

		DataPipelinesDTO pipe = new DataPipelinesDTO();
		alarmRule.setPipelines(List.of(pipe));
		alarmdto.setAlarmRule(alarmRule);

		ElasticSearchResponseDTO responseDTO = new ElasticSearchResponseDTO();
		ElasticSearchResponseDTO.OuterCondition.InnerCondition inner = new ElasticSearchResponseDTO.OuterCondition.InnerCondition();

		inner.setConditionName("status");
		inner.setConditionType("equals");
		inner.setConditionValues("ACTIVE");
		inner.setInnerLogicalOperator("AND");

		ElasticSearchResponseDTO.OuterCondition outer = new ElasticSearchResponseDTO.OuterCondition();

		outer.setOuterLogicalOperator("AND");
		outer.setInnerCondition(List.of(inner));
		responseDTO.setOuterConditions(List.of(outer));

		ConditionDefinitionDTO condition = new ConditionDefinitionDTO();
		condition.setConditions(responseDTO);
		alarmdto.setConditionDefinition(condition);

		RuleTemplateEntity ruleTemplateEntity = new RuleTemplateEntity();
		ruleTemplateEntity.setActionConditionId("GHCGC_23HH");
		ruleTemplateEntity.setAlarmActionId(List.of("wfbu"));
		when(ruleTemplateRepository.findById(anyString())).thenReturn(Optional.of(ruleTemplateEntity));

		when(mapper.map(any(), any(Class.class))).thenAnswer(invocation -> {
			Class<?> clazz = invocation.getArgument(1);
			return clazz.getDeclaredConstructor().newInstance();
		});
		RuleSeverityMaster severityMaster = new RuleSeverityMaster();
		severityMaster.setId("someSeverityId");
		lenient().when(ruleSeverityMasterRepository.findById("someSeverityId")).thenReturn(Optional.of(severityMaster));
		BuilderModeEntity mode = new BuilderModeEntity();
		doReturn(Optional.of(mode)).when(builderModeRepository).findById(any());

		lenient().when(warehouseIndexSetRepository.findByPipelineId(anyList())).thenReturn(new ArrayList<>());
		ResolutionModeMasterDataEntity resolution = new ResolutionModeMasterDataEntity();
		when(resolutionModeRepository.findById(anyString())).thenReturn(Optional.of(resolution));
		when(ruleBuilderRepository.findByRuleName("SUPER_RULE")).thenReturn(null);
		RuleTypeEntity ruleTypeEntity = new RuleTypeEntity();
		ruleTypeEntity.setId("someId");
		when(ruleTypeRepository.findById(nullable(String.class))).thenReturn(Optional.of(ruleTypeEntity));

		lenient().when(alarmTypeMasterRepository.findById(anyString())).thenReturn(Optional.of(new AlarmTypeMaster()));

		when(sequenceGeneratorConfig.generateId(any(), any(), any(), anyBoolean())).thenReturn("RULE-123");

		CustomApplicationInfoEntity appInfo = new CustomApplicationInfoEntity();
		appInfo.setRegisteredApplicationName("builder-app");
		when(customApplicationInfoRepository.findByApplicationName(any())).thenReturn(appInfo);

		when(dataLakeCategoryMasterRepository.findById(anyString()))
				.thenReturn(Optional.of(new DataLakeCategoryMaster()));

		when(scdfIntegrationService.createTask(any(), any(), any())).thenReturn(new ResponseDTO(true, "task ok", null));

		when(ruleBuilderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		MockedStatic<ElasticIndexUtil> utilMock = Mockito.mockStatic(ElasticIndexUtil.class);

		when(scdfIntegrationService.launchTask(any(), any(), any())).thenReturn(new ResponseDTO(true, "ok", null));

		ResponseDTO resp = rulePostServiceImpl.saveAlarm(alarmdto, false, "tmpl123");

		assertNotNull(resp);

		utilMock.close();
	}
	
	@Test
    void testGetLogicalEnumFromString_whenNull() throws Exception {
        Method method = RulePostServiceImpl.class.getDeclaredMethod("getLogicalEnumFromString", String.class);
        method.setAccessible(true);
        LogicalEnum result = (LogicalEnum) method.invoke(null, (Object) null);
        assertEquals(LogicalEnum.OR, result);
    }

    @Test
    void testGetLogicalEnumFromString_whenEmpty() throws Exception {
        Method method = RulePostServiceImpl.class.getDeclaredMethod("getLogicalEnumFromString", String.class);
        method.setAccessible(true);
        LogicalEnum result = (LogicalEnum) method.invoke(null, "");
        assertEquals(LogicalEnum.OR, result);
    }

	@Test
	void testSaveTemplate_WhenRuleAlarmDTOIsNull() throws Exception {
		RuleAlarmDTO ruleAlarmDTO = null;
		Method method = RulePostServiceImpl.class.getDeclaredMethod("saveTemplate", RuleAlarmDTO.class);
        method.setAccessible(true);
        InvocationTargetException exception = assertThrows(InvocationTargetException.class,() -> method.invoke(rulePostServiceImpl, ruleAlarmDTO));
        Throwable cause = exception.getCause();
        assertTrue(cause instanceof CatsCustomException);
        CatsCustomException cce = (CatsCustomException) cause;

        assertEquals(HttpStatus.BAD_REQUEST.toString(), cce.getErrorCode());
        assertEquals("object.not.null", cce.getErrorMsg());
	}
	
	@Test
	void testSaveTemplate_WhenResolutionModeIsNull() throws Exception {
		RuleAlarmDTO ruleAlarmDTO = new RuleAlarmDTO();
		ActionDefinitionDTO actionDefinition = new ActionDefinitionDTO();
		actionDefinition.setResolutionMode(null);
		ruleAlarmDTO.setActionDefinition(actionDefinition);
		BuildYourAlarmRulesDTO alarmRule = new BuildYourAlarmRulesDTO();
		alarmRule.setRuleName("SampleRuleName");
		alarmRule.setDwSourceIds(List.of("DW1"));
		ruleAlarmDTO.setAlarmRule(alarmRule);
		Method method = RulePostServiceImpl.class.getDeclaredMethod("saveTemplate", RuleAlarmDTO.class);
        method.setAccessible(true);
        InvocationTargetException exception = assertThrows(InvocationTargetException.class,() -> method.invoke(rulePostServiceImpl, ruleAlarmDTO));
        Throwable cause = exception.getCause();
        assertTrue(cause instanceof CatsCustomException);
        CatsCustomException cce = (CatsCustomException) cause;

        assertEquals(HttpStatus.BAD_REQUEST.toString(), cce.getErrorCode());
        assertEquals("resolution.mode.mandatory", cce.getErrorMsg());
	}
	
	@Test
	void testSaveTemplate_WhenResolutionModeIsEmpty() throws Exception {
		RuleAlarmDTO ruleAlarmDTO = new RuleAlarmDTO();
		ActionDefinitionDTO actionDefinition = new ActionDefinitionDTO();
		actionDefinition.setResolutionMode("");
		ruleAlarmDTO.setActionDefinition(actionDefinition);
		BuildYourAlarmRulesDTO alarmRule = new BuildYourAlarmRulesDTO();
		alarmRule.setRuleName("SampleRuleName");
		alarmRule.setDwSourceIds(List.of("DW1"));
		ruleAlarmDTO.setAlarmRule(alarmRule);
		Method method = RulePostServiceImpl.class.getDeclaredMethod("saveTemplate", RuleAlarmDTO.class);
		method.setAccessible(true);
		InvocationTargetException exception = assertThrows(InvocationTargetException.class,() -> method.invoke(rulePostServiceImpl, ruleAlarmDTO));
		Throwable cause = exception.getCause();
		assertTrue(cause instanceof CatsCustomException);
		CatsCustomException cce = (CatsCustomException) cause;
		
		assertEquals(HttpStatus.BAD_REQUEST.toString(), cce.getErrorCode());
		assertEquals("resolution.mode.mandatory", cce.getErrorMsg());
	}
	
	@Test
	void testMapToFilterGroup_WhenResponseDTOIsNull() {
		List<?> listFilter = RulePostServiceImpl.mapToFilterGroup(null);
		assertNull(listFilter);
	}
	
	@Test
	void testMapToFilterGroup_WhenOuterConditionsIsNull() {
	    ElasticSearchResponseDTO dto = new ElasticSearchResponseDTO();
	    dto.setOuterConditions(null);
	    List<?> result = RulePostServiceImpl.mapToFilterGroup(dto);
	    assertNull(result);
	}
	
	@Test
	void testSaveRule_WhenRuleAlarmDTOIsNull() throws Exception {
		RuleAlarmDTO ruleAlarmDTO = null;
		Method method = RulePostServiceImpl.class.getDeclaredMethod("saveRule", RuleAlarmDTO.class, String.class);
        method.setAccessible(true);
        InvocationTargetException exception = assertThrows(InvocationTargetException.class,() -> method.invoke(rulePostServiceImpl, ruleAlarmDTO, "SampleTemplateId"));
        Throwable cause = exception.getCause();
        assertTrue(cause instanceof CatsCustomException);
        CatsCustomException cce = (CatsCustomException) cause;

        assertEquals(HttpStatus.BAD_REQUEST.toString(), cce.getErrorCode());
        assertEquals("object.not.null", cce.getErrorMsg());
	}
	
	@Test
	void testSaveRule_WhenResolutionModeIsNull() throws Exception {
		RuleAlarmDTO ruleAlarmDTO = new RuleAlarmDTO();
		ActionDefinitionDTO actionDefinition = new ActionDefinitionDTO();
		actionDefinition.setResolutionMode(null);
		ruleAlarmDTO.setActionDefinition(actionDefinition);
		BuildYourAlarmRulesDTO alarmRule = new BuildYourAlarmRulesDTO();
		alarmRule.setRuleName("SampleRuleName");
		alarmRule.setDwSourceIds(List.of("DW1"));
		ruleAlarmDTO.setAlarmRule(alarmRule);
		Method method = RulePostServiceImpl.class.getDeclaredMethod("saveRule", RuleAlarmDTO.class, String.class);
        method.setAccessible(true);
        InvocationTargetException exception = assertThrows(InvocationTargetException.class,() -> method.invoke(rulePostServiceImpl, ruleAlarmDTO, "SampleTemplateId"));
        Throwable cause = exception.getCause();
        assertTrue(cause instanceof CatsCustomException);
        CatsCustomException cce = (CatsCustomException) cause;

        assertEquals(HttpStatus.BAD_REQUEST.toString(), cce.getErrorCode());
        assertEquals("resolution.mode.mandatory", cce.getErrorMsg());
	}
	
	@Test
	void testSaveRule_WhenResolutionModeIsEmpty() throws Exception {
		RuleAlarmDTO ruleAlarmDTO = new RuleAlarmDTO();
		ActionDefinitionDTO actionDefinition = new ActionDefinitionDTO();
		actionDefinition.setResolutionMode("");
		ruleAlarmDTO.setActionDefinition(actionDefinition);
		BuildYourAlarmRulesDTO alarmRule = new BuildYourAlarmRulesDTO();
		alarmRule.setRuleName("SampleRuleName");
		alarmRule.setDwSourceIds(List.of("DW1"));
		ruleAlarmDTO.setAlarmRule(alarmRule);
		Method method = RulePostServiceImpl.class.getDeclaredMethod("saveRule", RuleAlarmDTO.class, String.class);
		method.setAccessible(true);
		InvocationTargetException exception = assertThrows(InvocationTargetException.class,() -> method.invoke(rulePostServiceImpl, ruleAlarmDTO, "SampleTemplateId"));
		Throwable cause = exception.getCause();
		assertTrue(cause instanceof CatsCustomException);
		CatsCustomException cce = (CatsCustomException) cause;
		
		assertEquals(HttpStatus.BAD_REQUEST.toString(), cce.getErrorCode());
		assertEquals("resolution.mode.mandatory", cce.getErrorMsg());
	}
	
	@Test
	void testSaveTemplate_shouldThrowException_RuleNameAlreadyExist() throws Exception {
		RuleAlarmDTO ruleAlarmDTO = new RuleAlarmDTO();
		ActionDefinitionDTO actionDefinition = new ActionDefinitionDTO();
		actionDefinition.setResolutionMode("SampleResolutionMode");
		ruleAlarmDTO.setActionDefinition(actionDefinition);
		BuildYourAlarmRulesDTO alarmRule = new BuildYourAlarmRulesDTO();
		alarmRule.setRuleName("SampleRuleName");
		alarmRule.setDwSourceIds(List.of("DW1"));
		ruleAlarmDTO.setAlarmRule(alarmRule);
		when(ruleTemplateRepository.findByRuleName(ruleAlarmDTO.getAlarmRule().getRuleName())).thenReturn(Optional.of(new RuleTemplateEntity()));
		Method method = RulePostServiceImpl.class.getDeclaredMethod("saveTemplate", RuleAlarmDTO.class);
		method.setAccessible(true);
		
		InvocationTargetException exception = assertThrows(InvocationTargetException.class,() -> method.invoke(rulePostServiceImpl, ruleAlarmDTO));
        Throwable cause = exception.getCause();
        assertTrue(cause instanceof CatsCustomException);
        CatsCustomException cce = (CatsCustomException) cause;

        assertEquals(HttpStatus.BAD_REQUEST.toString(), cce.getErrorCode());
        assertEquals("rule.name.already.exists", cce.getErrorMsg());
	}
	
	@Test
	void testSaveRule_shouldThrowException_RuleNameAlreadyExist() throws Exception {
		RuleAlarmDTO ruleAlarmDTO = new RuleAlarmDTO();
		ActionDefinitionDTO actionDefinition = new ActionDefinitionDTO();
		actionDefinition.setResolutionMode("SampleResolutionMode");
		ruleAlarmDTO.setActionDefinition(actionDefinition);
		BuildYourAlarmRulesDTO alarmRule = new BuildYourAlarmRulesDTO();
		alarmRule.setRuleName("SampleRuleName");
		alarmRule.setDwSourceIds(List.of("DW1"));
		ruleAlarmDTO.setAlarmRule(alarmRule);
		when(ruleBuilderRepository.findByRuleName(ruleAlarmDTO.getAlarmRule().getRuleName())).thenReturn(new RuleBuilderEntity());
		Method method = RulePostServiceImpl.class.getDeclaredMethod("saveRule", RuleAlarmDTO.class, String.class);
		method.setAccessible(true);
		
		InvocationTargetException exception = assertThrows(InvocationTargetException.class,() -> method.invoke(rulePostServiceImpl, ruleAlarmDTO, null));
        Throwable cause = exception.getCause();
        assertTrue(cause instanceof CatsCustomException);
        CatsCustomException cce = (CatsCustomException) cause;

        assertEquals(HttpStatus.BAD_REQUEST.toString(), cce.getErrorCode());
        assertEquals("rule.name.already.exists", cce.getErrorMsg());
	}
	
	@Test
	void testMapToFilterGroup_whenOuterLogicalOperatorIsNull_shouldDefaultToOR() {
	    ElasticSearchResponseDTO responseDTO = new ElasticSearchResponseDTO();
	    ElasticSearchResponseDTO.OuterCondition.InnerCondition inner =
	            new ElasticSearchResponseDTO.OuterCondition.InnerCondition();
	    inner.setConditionName("status");
	    inner.setConditionType("equals");
	    inner.setConditionValues("ACTIVE");
	    inner.setInnerLogicalOperator("AND");

	    ElasticSearchResponseDTO.OuterCondition outer =
	            new ElasticSearchResponseDTO.OuterCondition();
	    outer.setOuterLogicalOperator(null);
	    outer.setInnerCondition(List.of(inner));

	    responseDTO.setOuterConditions(List.of(outer));

	    List<ElasticSearchFilterGroupDTO> result = RulePostServiceImpl.mapToFilterGroup(responseDTO);

	    assertNotNull(result);
	    assertEquals(1, result.size());
	    assertEquals(LogicalEnum.OR, result.get(0).getLogical());
	}
	
	@Test
	void testMapToFilterGroup_whenOuterLogicalOperatorIsBlank_shouldDefaultToOR() {
	    ElasticSearchResponseDTO responseDTO = new ElasticSearchResponseDTO();
	    ElasticSearchResponseDTO.OuterCondition.InnerCondition inner =
	            new ElasticSearchResponseDTO.OuterCondition.InnerCondition();
	    inner.setConditionName("status");
	    inner.setConditionType("equals");
	    inner.setConditionValues("ACTIVE");
	    inner.setInnerLogicalOperator("AND");

	    ElasticSearchResponseDTO.OuterCondition outer =
	            new ElasticSearchResponseDTO.OuterCondition();
	    outer.setOuterLogicalOperator("   ");
	    outer.setInnerCondition(List.of(inner));

	    responseDTO.setOuterConditions(List.of(outer));

	    List<ElasticSearchFilterGroupDTO> result = RulePostServiceImpl.mapToFilterGroup(responseDTO);

	    assertNotNull(result);
	    assertEquals(LogicalEnum.OR, result.get(0).getLogical());
	}
	
	@Test
	void testMapToFilterGroup_whenSameInnerLogicalOperator_shouldAddToExistingGroup() throws Exception {
	    Method logicalMethod = RulePostServiceImpl.class.getDeclaredMethod("getLogicalEnumFromString", String.class);
	    logicalMethod.setAccessible(true);
	    LogicalEnum logicalEnum = (LogicalEnum) logicalMethod.invoke(null, "AND");
	    assertEquals(LogicalEnum.AND, logicalEnum);
	    ElasticSearchResponseDTO.OuterCondition.InnerCondition inner1 =
	            new ElasticSearchResponseDTO.OuterCondition.InnerCondition();
	    inner1.setConditionName("status");
	    inner1.setConditionType("equals");
	    inner1.setConditionValues("ACTIVE");
	    inner1.setInnerLogicalOperator("AND");

	    ElasticSearchResponseDTO.OuterCondition.InnerCondition inner2 =
	            new ElasticSearchResponseDTO.OuterCondition.InnerCondition();
	    inner2.setConditionName("type");
	    inner2.setConditionType("equals");
	    inner2.setConditionValues("ERROR");
	    inner2.setInnerLogicalOperator("AND");

	    ElasticSearchResponseDTO.OuterCondition outer =
	            new ElasticSearchResponseDTO.OuterCondition();
	    outer.setOuterLogicalOperator("AND");
	    outer.setInnerCondition(List.of(inner1, inner2));

	    ElasticSearchResponseDTO responseDTO = new ElasticSearchResponseDTO();
	    responseDTO.setOuterConditions(List.of(outer));

	    List<com.in2it.cats.workstation.elastic.module.model.ElasticSearchFilterGroupDTO> result =
	            RulePostServiceImpl.mapToFilterGroup(responseDTO);

	    assertNotNull(result);
	    assertEquals(1, result.size());

	    var outerGroup = result.get(0);
	    assertEquals(LogicalEnum.AND, outerGroup.getLogical());

	    assertEquals(1, outerGroup.getGroups().size());

	    var innerGroup = outerGroup.getGroups().get(0);
	    assertEquals(LogicalEnum.AND, innerGroup.getLogical());

	    assertEquals(2, innerGroup.getFilters().size());
	}

	@Test
	void testSaveRule_whenCreateTaskThrowsException_shouldThrowCatsCustomException() throws Exception {
	    RuleAlarmDTO ruleAlarmDTO = createValidRuleAlarmDTO();
	    RuleTemplateEntity templateEntity = new RuleTemplateEntity();
	    templateEntity.setId("TEMPLATE_01");

	    when(ruleTemplateRepository.findById("TEMPLATE_01"))
	            .thenReturn(Optional.of(templateEntity));

	    when(ruleTemplateRepository.save(any(RuleTemplateEntity.class)))
	            .thenAnswer(inv -> inv.getArgument(0));

	    when(ruleBuilderRepository.findByRuleName(any()))
	            .thenReturn(null);

	    RuleBuilderEntity savedEntity = new RuleBuilderEntity();
	    savedEntity.setRuleId("RULE_001");

	    when(ruleBuilderRepository.save(any()))
	            .thenReturn(savedEntity);

	    when(sequenceGeneratorConfig.generateId(any(), any(), any(), anyBoolean()))
	            .thenReturn("RULE_001");

	    CustomApplicationInfoEntity entity = new CustomApplicationInfoEntity();
	    entity.setRegisteredApplicationName("rule-task");

	    when(customApplicationInfoRepository.findByApplicationName(any()))
	            .thenReturn(entity);
	    when(scdfIntegrationService.createTask(any(), any(), any()))
	            .thenThrow(new RuntimeException("SCDF down"));

	    Method method = RulePostServiceImpl.class
	            .getDeclaredMethod("saveRule", RuleAlarmDTO.class, String.class);
	    method.setAccessible(true);
	    InvocationTargetException ex = assertThrows(
	            InvocationTargetException.class,
	            () -> method.invoke(rulePostServiceImpl, ruleAlarmDTO, "TEMPLATE_01")
	    );
	    Throwable cause = ex.getCause();
	    assertTrue(cause instanceof CatsCustomException);

	    CatsCustomException catsEx = (CatsCustomException) cause;
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), catsEx.getErrorCode());
	    assertEquals("core.srv.issue", catsEx.getErrorMsg());
	}

	
	private RuleAlarmDTO createValidRuleAlarmDTO() {

	    ActionDefinitionDTO action = new ActionDefinitionDTO();
	    action.setResolutionMode("AUTO");

	    MetricCategoryDTO category = new MetricCategoryDTO();
	    category.setMetricCategoryName("CPU");
	    category.setMetricTypes(List.of("USAGE"));

	    MetricsDTO metrics = new MetricsDTO();
	    metrics.setPipelineId("PIPE_1");
	    metrics.setMetricCategories(List.of(category));

	    DataPipelinesDTO pipeline = new DataPipelinesDTO();
	    pipeline.setSourceId("PIPE_1");

	    BuildYourAlarmRulesDTO alarmRule = new BuildYourAlarmRulesDTO();
	    alarmRule.setRuleName("TEST_RULE");
	    alarmRule.setMetrics(List.of(metrics));
	    alarmRule.setPipelines(List.of(pipeline));

	    ConditionDefinitionDTO condition = new ConditionDefinitionDTO();
	    condition.setConditions(createValidElasticSearchResponseDTO());

	    RuleAlarmDTO dto = new RuleAlarmDTO();
	    dto.setAlarmRule(alarmRule);
	    dto.setConditionDefinition(condition);
	    dto.setActionDefinition(action);

	    return dto;
	}

	private ElasticSearchResponseDTO createValidElasticSearchResponseDTO() {

	    ElasticSearchResponseDTO.OuterCondition.InnerCondition inner =
	            new ElasticSearchResponseDTO.OuterCondition.InnerCondition();

	    inner.setConditionName("status");
	    inner.setConditionType("equals");
	    inner.setConditionValues("ACTIVE");
	    inner.setInnerLogicalOperator("AND");

	    ElasticSearchResponseDTO.OuterCondition outer =
	            new ElasticSearchResponseDTO.OuterCondition();

	    outer.setOuterLogicalOperator("");
	    outer.setInnerCondition(List.of(inner));

	    ElasticSearchResponseDTO dto = new ElasticSearchResponseDTO();
	    dto.setOuterConditions(List.of(outer));

	    return dto;
	}
	
	@Test
	void testSaveRule_whenLaunchTaskThrowsException_shouldThrowCatsCustomException() throws Exception {

		RuleAlarmDTO ruleAlarmDTO = createValidRuleAlarmDTO();
	    RuleTemplateEntity templateEntity = new RuleTemplateEntity();
	    templateEntity.setId("TEMPLATE_01");

	    when(ruleTemplateRepository.findById("TEMPLATE_01"))
	            .thenReturn(Optional.of(templateEntity));

	    when(ruleTemplateRepository.save(any(RuleTemplateEntity.class)))
	            .thenAnswer(inv -> inv.getArgument(0));

	    when(ruleBuilderRepository.findByRuleName(any()))
	            .thenReturn(null);

	    RuleBuilderEntity savedEntity = new RuleBuilderEntity();
	    savedEntity.setRuleId("RULE_001");
	    savedEntity.setRuleType("SampleRuleType");
	    
	    DataPipelinesStructure dataPipelinesStructure = new DataPipelinesStructure();
	    dataPipelinesStructure.setSourceId("SampleSourceId");
	    dataPipelinesStructure.setPipelineIds(List.of("PipelineId"));
	    
	    savedEntity.setPipelines(List.of(dataPipelinesStructure));
	    
	    ElasticSearchResponseDTO elasticSearchResponseDTO = new ElasticSearchResponseDTO();
	    OuterCondition outerCondition = new OuterCondition();
	    InnerCondition innerCondition = new InnerCondition();
	    innerCondition.setConditionName("SampleConditionName");
	    outerCondition.setInnerCondition(List.of(innerCondition));
	    elasticSearchResponseDTO.setOuterConditions(List.of(outerCondition));
	    
	    savedEntity.setInternalCondition(rulePostServiceImpl.mapToFilterGroup(elasticSearchResponseDTO));
	    savedEntity.setDwSourceIds(List.of("DW_1"));
	    savedEntity.setSeverityId("SEV_1");
	    savedEntity.setBuilderMode("BM_1");
	    savedEntity.setAlarmActionId(List.of("ALARM_1"));
	    savedEntity.setResolutionMode("RES_1");

	    when(ruleBuilderRepository.save(any()))
	            .thenReturn(savedEntity);

	    when(sequenceGeneratorConfig.generateId(any(), any(), any(), anyBoolean()))
	            .thenReturn("RULE_001");

	    CustomApplicationInfoEntity entity = new CustomApplicationInfoEntity();
	    entity.setRegisteredApplicationName("rule-task");

	    when(customApplicationInfoRepository.findByApplicationName(any()))
	            .thenReturn(entity);
	    
	    try (MockedStatic<ElasticIndexUtil> mockedStatic = Mockito.mockStatic(ElasticIndexUtil.class)) {
	        mockedStatic.when(() -> ElasticIndexUtil.checkAndCreateIndex(anyString(), anyString(), any()))
	                .thenReturn(true);

	        ResponseDTO responseDTO = new ResponseDTO(true, "Task created", null);
	        when(scdfIntegrationService.createTask(any(), any(), any()))
	                .thenReturn(responseDTO);
	        
	        WarehouseIndexSetEntity warehouseIndexSet = new WarehouseIndexSetEntity();
	        Indices indices = new Indices();
	        indices.setIndexName("SampleIndexName");
	        warehouseIndexSet.setIndicesList(List.of(indices));
	        
	        when(warehouseIndexSetRepository.findByPipelineId(anyList())).thenReturn(List.of(warehouseIndexSet));
	        
	        RuleTypeEntity ruleTypeEntity = new RuleTypeEntity("SampleID", "SampleRuleType");
	        when(ruleTypeRepository.findById(anyString())).thenReturn(Optional.of(ruleTypeEntity));
	        
	        DataLakeCategoryMaster dataLakeCategoryMaster = new DataLakeCategoryMaster();
	        dataLakeCategoryMaster.setId("SampleID");
	        when(dataLakeCategoryMasterRepository.findById(anyString())).thenReturn(Optional.of(dataLakeCategoryMaster));
	        
	        RuleSeverityMaster ruleSeverityMaster = new RuleSeverityMaster("SampleId", "SampleName", "SampleCplor");
	        when(ruleSeverityMasterRepository.findById(anyString())).thenReturn(Optional.of(ruleSeverityMaster));
	        
	        BuilderModeEntity builderModeEntity = new BuilderModeEntity();
	        builderModeEntity.setId("SampleID");
	        builderModeEntity.setName("SampleName");
	        when(builderModeRepository.findById(anyString())).thenReturn(Optional.of(builderModeEntity));
	        
	        AlarmThresholdConditionEntity alarmThresholdConditionEntity = new AlarmThresholdConditionEntity("SampleId", "SampleName");
	        lenient().when(alarmThresholdConditionRepository.findById(anyString())).thenReturn(Optional.of(alarmThresholdConditionEntity));
	        
	        ResolutionModeMasterDataEntity resolutionModeMasterDataEntity = new ResolutionModeMasterDataEntity();
	        resolutionModeMasterDataEntity.setId("SampleId");
	        resolutionModeMasterDataEntity.setName("SampleName");
	        when(resolutionModeRepository.findById(anyString())).thenReturn(Optional.of(resolutionModeMasterDataEntity));
	        
	        AlarmTypeMaster alarmTypeMaster = new AlarmTypeMaster();
	        alarmTypeMaster.setId("SampleId");
	        alarmTypeMaster.setName("SampleName");
	        when(alarmTypeMasterRepository.findAllByIdIn(any())).thenReturn(List.of(alarmTypeMaster));
	        
	        when(scdfIntegrationService.launchTask(anyString(), any(), any())).thenThrow(new RuntimeException("SCDF Down"));
	        
	        Method method = RulePostServiceImpl.class.getDeclaredMethod("saveRule", RuleAlarmDTO.class, String.class);
	        method.setAccessible(true);

	        InvocationTargetException ex = assertThrows(
	                InvocationTargetException.class,
	                () -> method.invoke(rulePostServiceImpl, ruleAlarmDTO, "TEMPLATE_01")
	        );

	        Throwable cause = ex.getCause();

	        assertTrue(cause instanceof CatsCustomException);
	        CatsCustomException catsEx = (CatsCustomException) cause;
	        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), catsEx.getErrorCode());
	        assertEquals("core.srv.issue", catsEx.getErrorMsg());
	    	}
		}

	@Test
	void testGetRuleBuilderLogic_whenRepositoryThrowsException_shouldGoToCatchBlock() throws Exception {
	    RuleBuilderEntity savedRule = new RuleBuilderEntity();
	    savedRule.setInternalCondition(new ArrayList<>());
	    DataPipelinesStructure pipeline = new DataPipelinesStructure();
	    pipeline.setPipelineIds(List.of("PIPE_1"));
	    savedRule.setPipelines(List.of(pipeline));

	    when(warehouseIndexSetRepository.findByPipelineId(anyList()))
	            .thenThrow(new RuntimeException("Mongo down"));
	    
	    Method method = RulePostServiceImpl.class.getDeclaredMethod("getRuleBuilderLogic", RuleBuilderEntity.class);
	    method.setAccessible(true);

	    InvocationTargetException ex = assertThrows(
	            InvocationTargetException.class,
	            () -> method.invoke(rulePostServiceImpl, savedRule)
	    );

	    Throwable cause = ex.getCause();

	    assertTrue(cause instanceof CatsCustomException);
	    CatsCustomException catsEx = (CatsCustomException) cause;
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), catsEx.getErrorCode());
	    assertEquals("rule.builder.logic.dto", catsEx.getErrorMsg());
	}

	@Test
	void testGetRuleBuilder_whenRuleTypeNotFound_shouldThrowCatsCustomException() throws Exception {
	    RuleBuilderEntity savedRule = new RuleBuilderEntity();
	    savedRule.setRuleType("RT_1");
	    savedRule.setDwSourceIds(List.of("DW_1"));
	    savedRule.setSeverityId("SEV_1");
	    savedRule.setBuilderMode("BM_1");
	    savedRule.setAlarmActionId(List.of("ALARM_1"));
	    savedRule.setResolutionMode("RES_1");
	    when(ruleTypeRepository.findById("RT_1")).thenReturn(Optional.empty());
	    Method method = RulePostServiceImpl.class.getDeclaredMethod("getRuleBuilder", RuleBuilderEntity.class);
	    method.setAccessible(true);

	    InvocationTargetException ex = assertThrows(
	            InvocationTargetException.class,
	            () -> method.invoke(rulePostServiceImpl, savedRule)
	    );

	    Throwable cause = ex.getCause();
	    assertTrue(cause instanceof CatsCustomException);
	    CatsCustomException catsEx = (CatsCustomException) cause;
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), catsEx.getErrorCode());
	    assertEquals("rule.builder.dto", catsEx.getErrorMsg());
	}

	@Test
	void testGetRuleBuilder_whenDataLakeNotFound_shouldThrowCatsCustomException() throws Exception {
	    RuleBuilderEntity savedRule = new RuleBuilderEntity();
	    savedRule.setRuleType("RT_1");
	    savedRule.setDwSourceIds(List.of("DW_1"));
	    savedRule.setSeverityId("SEV_1");
	    savedRule.setBuilderMode("BM_1");
	    savedRule.setAlarmActionId(List.of("ALARM_1"));
	    savedRule.setResolutionMode("RES_1");

	    when(ruleTypeRepository.findById("RT_1")).thenReturn(Optional.of(new RuleTypeEntity()));
	    when(dataLakeCategoryMasterRepository.findById("DW_1")).thenReturn(Optional.empty());

	    Method method = RulePostServiceImpl.class.getDeclaredMethod("getRuleBuilder", RuleBuilderEntity.class);
	    method.setAccessible(true);

	    InvocationTargetException ex = assertThrows(
	            InvocationTargetException.class,
	            () -> method.invoke(rulePostServiceImpl, savedRule)
	    );

	    CatsCustomException catsEx = (CatsCustomException) ex.getCause();
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), catsEx.getErrorCode());
	    assertEquals("rule.builder.dto", catsEx.getErrorMsg());
	}

	@Test
	void testGetRuleBuilder_whenRuleSeverityNotFound_shouldThrowCatsCustomException() throws Exception {

	    RuleBuilderEntity savedRule = new RuleBuilderEntity();
	    savedRule.setRuleType("RT_1");
	    savedRule.setDwSourceIds(List.of("DW_1"));
	    savedRule.setSeverityId("SEV_1");
	    savedRule.setBuilderMode("BM_1");
	    savedRule.setAlarmActionId(List.of("ALARM_1"));
	    savedRule.setResolutionMode("RES_1");

	    when(ruleTypeRepository.findById("RT_1")).thenReturn(Optional.of(new RuleTypeEntity()));

	    when(dataLakeCategoryMasterRepository.findById("DW_1")).thenReturn(Optional.of(new DataLakeCategoryMaster()));
	    when(ruleSeverityMasterRepository.findById("SEV_1")).thenReturn(Optional.empty());

	    Method method = RulePostServiceImpl.class.getDeclaredMethod("getRuleBuilder", RuleBuilderEntity.class);
	    method.setAccessible(true);

	    InvocationTargetException ex = assertThrows(
	            InvocationTargetException.class,
	            () -> method.invoke(rulePostServiceImpl, savedRule)
	    );

	    CatsCustomException catsEx = (CatsCustomException) ex.getCause();
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), catsEx.getErrorCode());
	    assertEquals("rule.builder.dto", catsEx.getErrorMsg());
	}
	
	@Test
	void testGetRuleBuilder_whenBuilderModeNotFound_shouldThrowCatsCustomException() throws Exception {
	    RuleBuilderEntity savedRule = new RuleBuilderEntity();
	    savedRule.setRuleType("RT_1");
	    savedRule.setDwSourceIds(List.of("DW_1"));
	    savedRule.setSeverityId("SEV_1");
	    savedRule.setBuilderMode("BM_1");
	    savedRule.setAlarmActionId(List.of("ALARM_1"));
	    savedRule.setResolutionMode("RES_1");

	    when(ruleTypeRepository.findById("RT_1")).thenReturn(Optional.of(new RuleTypeEntity()));

	    when(dataLakeCategoryMasterRepository.findById("DW_1")).thenReturn(Optional.of(new DataLakeCategoryMaster()));

	    when(ruleSeverityMasterRepository.findById("SEV_1")).thenReturn(Optional.of(new RuleSeverityMaster()));

	    when(builderModeRepository.findById("BM_1")).thenReturn(Optional.empty());

	    Method method = RulePostServiceImpl.class.getDeclaredMethod("getRuleBuilder", RuleBuilderEntity.class);
	    method.setAccessible(true);

	    InvocationTargetException ex = assertThrows(
	            InvocationTargetException.class,
	            () -> method.invoke(rulePostServiceImpl, savedRule)
	    );

	    CatsCustomException catsEx = (CatsCustomException) ex.getCause();
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), catsEx.getErrorCode());
	    assertEquals("rule.builder.dto", catsEx.getErrorMsg());
	}
	
	@Test
	void shouldThrowCatsCustomException_WhenAlarmThresholdConditionNotFound() throws Exception {
	    RuleBuilderEntity savedRule = new RuleBuilderEntity();
	    savedRule.setRuleType("RULE_TYPE_ID");
	    savedRule.setDwSourceIds(List.of("DW_SOURCE_ID"));
	    savedRule.setSeverityId("SEVERITY_ID");
	    savedRule.setBuilderMode("BUILDER_MODE_ID");
	    savedRule.setResolutionMode("RESOLUTION_MODE_ID");
	    savedRule.setAlarmActionId(List.of("ALARM_ACTION_ID"));

	    savedRule.setActionConditionId("ACTION_CONDITION_ID");

	    when(ruleTypeRepository.findById(anyString())).thenReturn(Optional.of(new RuleTypeEntity()));

	    DataLakeCategoryMaster dl = new DataLakeCategoryMaster();
	    dl.setTitle("DL");
	    when(dataLakeCategoryMasterRepository.findById(anyString()))
	            .thenReturn(Optional.of(dl));

	    when(ruleSeverityMasterRepository.findById(anyString()))
	            .thenReturn(Optional.of(new RuleSeverityMaster()));

	    when(builderModeRepository.findById(anyString()))
	            .thenReturn(Optional.of(new BuilderModeEntity()));

	    lenient().when(resolutionModeRepository.findById(anyString()))
	            .thenReturn(Optional.of(new ResolutionModeMasterDataEntity()));

	    lenient().when(alarmTypeMasterRepository.findAllByIdIn(anyList()))
	            .thenReturn(List.of());

	    when(alarmThresholdConditionRepository.findById(anyString()))
	            .thenReturn(Optional.empty());

	    Method method = RulePostServiceImpl.class
	            .getDeclaredMethod("getRuleBuilder", RuleBuilderEntity.class);
	    method.setAccessible(true);

	    InvocationTargetException ex = assertThrows(
	            InvocationTargetException.class,
	            () -> method.invoke(rulePostServiceImpl, savedRule)
	    );

	    Throwable cause = ex.getCause();
	    assertTrue(cause instanceof CatsCustomException);

	    CatsCustomException outer = (CatsCustomException) cause;

	    assertEquals("rule.builder.dto", outer.getErrorMsg());
	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), outer.getErrorCode());

	    Throwable inner = outer.getCause();
	    assertTrue(inner instanceof CatsCustomException);

	    CatsCustomException innerCats = (CatsCustomException) inner;
	    assertEquals("rule.alarm.threshold.not.found", innerCats.getErrorMsg());
	    assertEquals(HttpStatus.NOT_FOUND.toString(), innerCats.getErrorCode());

	}


	
}
