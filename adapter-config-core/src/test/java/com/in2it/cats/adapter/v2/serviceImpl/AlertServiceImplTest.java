package com.in2it.cats.adapter.v2.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static com.in2it.cats.adapter.config.LocatDateAndTimeUtils.localDateAndTime_10;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;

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
import com.in2it.cats.adapter.v2.dto.AlertDefinitionDTO;
import com.in2it.cats.adapter.v2.dto.AlertDefinitionDTO.AlertConfigurationDTO;
import com.in2it.cats.adapter.v2.dto.AlertQueryDTO;
import com.in2it.cats.adapter.v2.dto.AlertSummaryDTO;
import com.in2it.cats.adapter.v2.dto.EventClassificationIdsDTO;
import com.in2it.cats.adapter.v2.entity.AlertDefinitionEntity;
import com.in2it.cats.adapter.v2.entity.AlertDefinitionEntity.AlertAction;
import com.in2it.cats.adapter.v2.entity.AlertDefinitionEntity.AlertConfiguration;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity.EventClearCondition;
import com.in2it.cats.adapter.v2.entity.EventClassificationEntity.SchemaName;
import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity;

@ExtendWith(MockitoExtension.class)
public class AlertServiceImplTest {

	@InjectMocks
	private AlertServiceImpl alertServiceImpl;

	@Mock
	AlertDefinitionRepository alertDefinitionRepository;
	@Mock
	private EventClassificationRepository eventClassificationRepository;

	@Mock
	private ActionAlertRepository actionAlertRepository;

	@Mock
	private InegrationToolRepository inegrationToolRepository;

	@Mock
	private TimeUnitRepository timeUnitRepository;
	@Mock
	private ModelMapper modelMapper;

	@Mock
	private IntegrationMasterRepository integrationMasterRepository;

	@Mock
	private IntegrationInfoRepository integrationInfoRepository;
	@Mock
	private TaskServiceImpl taskServiceImpl;
	@Mock
	private MongoTemplate mongoTemplate;

//	@BeforeEach
//	void setUp() {
//		MockitoAnnotations.openMocks(this);
//
//	}

	@Test
	void testGetAvailableFilterKeysWithCounts() {
		EventClassificationEntity entity1 = new EventClassificationEntity();
		entity1.setEventClassificationId("GPN_RY_123");
		entity1.setEventClassificationName("Name1");
		entity1.setOrigin("Origin1");
		entity1.setCreatedOn(LocalDateTime.now());
		entity1.setUpdatedOn(LocalDateTime.now());

		EventClassificationEntity.EventClassificationTagging tagging1 = new EventClassificationEntity.EventClassificationTagging();
		tagging1.setGroupBy("Group1");
		tagging1.setCategory(List.of("Cat1"));
		tagging1.setLowlevelCategory(List.of("Low1"));
		tagging1.setAssociatedSubCategory(List.of("Sub1"));
		entity1.setEventClassificationTagging(tagging1);

		EventClassificationEntity.SchemaName schema1 = new EventClassificationEntity.SchemaName();
		schema1.setFlag(true);
		schema1.setSchema("SchemaA");
		entity1.setSchemaName(Collections.singletonList(schema1));

		when(mongoTemplate.find(any(Query.class), eq(EventClassificationEntity.class)))
				.thenReturn(Collections.singletonList(entity1));

		ResponseDTO response = alertServiceImpl.getAvailableFilterKeysWithCounts();

		Map<String, Integer> map = (Map<String, Integer>) response.getData();

		assertEquals(1, map.get(AlertServiceConstants.EVENT_CLASSIFICATION_NAME_WITH_SPACE));
		assertEquals(1, map.get(AlertServiceConstants.ORIGIN_CAPITALIZE));
		assertEquals(1, map.get(AlertServiceConstants.SCHEMA_CAPITALIZE));
		assertEquals(1, map.get(AlertServiceConstants.GROUP_BY));
		assertEquals(1, map.get(AlertServiceConstants.CATEGORY_CAPITALIZE));
		assertEquals(1, map.get(AlertServiceConstants.LOW_LEVEL_CATEGORY));
		assertEquals(1, map.get(AlertServiceConstants.ASSOCIATED_SUB_CATEGORY));
		assertEquals(1, map.get(AlertServiceConstants.CREATED_DATE));
		assertEquals(1, map.get(AlertServiceConstants.LAST_UPDATED));
	}

	@Test
	void testcheckUniqueAlertName() {
		AlertDefinitionEntity alertDefinitionEntity = new AlertDefinitionEntity();
		alertDefinitionEntity.setAlertName("Action");
		alertDefinitionEntity.setAlertDescription("Due to action");
		when(alertDefinitionRepository.findByAlertName("ydvvh")).thenReturn(Optional.empty());
		ResponseDTO response = alertServiceImpl.checkUniqueAlertName("ydvvh");
//		verify(alertDefinitionRepository, times(0)).findByAlertName("ydvvh");

	}

	@Test
	void testAlertAlreadyExists() {
		AlertDefinitionEntity entity = new AlertDefinitionEntity();
		Optional<AlertDefinitionEntity> optionalEntity = Optional.of(entity);
//		when(alertDefinitionRepository.findByAlertName(anyString())).thenReturn(optionalEntity);
		ResponseDTO response = alertServiceImpl.checkUniqueAlertName("test");
		assertEquals(true, response.isSuccess());

	}

	@Test
	void testgetAlertDefinition() {
		int page = 0;
		int size = 10;
		AlertDefinitionEntity alertDefinitionEntity = new AlertDefinitionEntity();
		AlertConfiguration alertConfiguration = new AlertConfiguration();
		AlertAction action = new AlertAction();
		action.setAlertAction("bcjb");
		alertDefinitionEntity.setAlertActions(List.of(action));
		Page<AlertDefinitionEntity> alertPage = new PageImpl<>(Collections.singletonList(alertDefinitionEntity));
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdOn"));
		when(alertDefinitionRepository.findByAlertNameContainingIgnoreCase("hvvvy", pageable)).thenReturn(alertPage);
		AlertSummaryDTO alertSummaryDTO = new AlertSummaryDTO();
		alertDefinitionEntity.setAlertConfiguration(alertConfiguration);
		List<AlertDefinitionEntity> alertList = alertPage.getContent();

		alertSummaryDTO.setAlertType("jbb");
		alertSummaryDTO.setAlertName("buuub");
		alertSummaryDTO.setCategory(List.of("jbbbuj", "udvyv"));
		alertSummaryDTO.setAlertAction(List.of("knn", "nnsn"));
		List<AlertSummaryDTO> alertSummaryList = List.of(alertSummaryDTO);
		Map<String, Object> responseMap = new HashMap<>();
		responseMap.put("alerts", alertSummaryList);
		ResponseDTO responseDTO = alertServiceImpl.getAlertDefinition(page, size, "hvvvy");
		assertEquals(true, responseDTO.isSuccess());

	}

	@Test
	void testSaveAlertDefinition_UpdateExistingAlert() {
		AlertDefinitionDTO dto = new AlertDefinitionDTO();
		dto.setId("HIB_123HH");
		dto.setAlertName("UpdatedAlert");

		AlertConfigurationDTO configuration = new AlertConfigurationDTO();
		configuration.setAlertWaitTime(123l);
		configuration.setAlertStatus(true);
		dto.setAlertConfiguration(configuration);

		dto.setDraft(false);
		AlertConfiguration configuration2 = new AlertConfiguration();
		configuration2.setAlertStatus(true);
		AlertDefinitionEntity existing = new AlertDefinitionEntity();
		existing.setId("HIB_123HH");
		existing.setAlertName("OldAlert");
		existing.setAlertConfiguration(configuration2);
		existing.setStatus(AlertServiceConstants.ENABLE);

		AlertDefinitionEntity mapped = new AlertDefinitionEntity();
		mapped.setId("HIB_123HH");
		mapped.setAlertName("UpdatedAlert");
		mapped.setAlertConfiguration(configuration2);
		mapped.setStatus(AlertServiceConstants.ENABLE);

		when(alertDefinitionRepository.findById("HIB_123HH")).thenReturn(Optional.of(existing));
		when(modelMapper.map(dto, AlertDefinitionEntity.class)).thenReturn(mapped);
		when(alertDefinitionRepository.save(mapped)).thenReturn(mapped);

		ResponseDTO response = alertServiceImpl.saveAlertDefinition(dto);

		AlertDefinitionEntity result = (AlertDefinitionEntity) response.getData();

		assertEquals("UpdatedAlert", result.getAlertName());

		verify(taskServiceImpl).destroyTask("OldAlert");
		verify(taskServiceImpl).unschedule("OldAlert-schedule");

		verify(taskServiceImpl).createTask("HIB_123HH", "UpdatedAlert");
		verify(taskServiceImpl).launchTask("HIB_123HH", "UpdatedAlert");
		verify(taskServiceImpl).scheduleTask("HIB_123HH", "UpdatedAlert");
	}

	@Test
	void testFilterComponentByKey_WithSearchValue() {

		String headerKey = AlertServiceConstants.EVENT_CLASSIFICATION_NAME_WITH_SPACE;
		String searchValue = "TestEvent";

		EventClassificationEntity.EventClassificationTagging tagging = new EventClassificationEntity.EventClassificationTagging();
		tagging.setCategory(List.of("vv"));
		tagging.setGroupBy("Group1");

		EventClassificationEntity entity1 = new EventClassificationEntity();
		entity1.setEventClassificationId("E1");
		entity1.setEventClassificationName("TestEvent1");
		entity1.setOrigin("Origin1");
		entity1.setEventClassificationTagging(tagging);
		entity1.setCreatedOn(LocalDateTime.of(2025, 11, 17, 10, 0));
		entity1.setUpdatedOn(LocalDateTime.of(2025, 11, 17, 12, 0));

		EventClassificationEntity entity2 = new EventClassificationEntity();
		entity2.setEventClassificationId("E2");
		entity2.setEventClassificationName("TestEvent2");
		entity2.setOrigin("Origin2");
		entity2.setEventClassificationTagging(tagging);
		entity2.setCreatedOn(LocalDateTime.of(2025, 11, 16, 10, 0));
		entity2.setUpdatedOn(LocalDateTime.of(2025, 11, 16, 12, 0));

		List<EventClassificationEntity> entities = List.of(entity1, entity2);

		when(mongoTemplate.find(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(entities);

		when(mongoTemplate.count(any(Query.class), eq(EventClassificationEntity.class)))
				.thenReturn((long) entities.size());

		Map<String, String> createdMap = Map.of(entity1.getEventClassificationId(), "2025-11-17",
				entity2.getEventClassificationId(), "2025-11-16");
		Map<String, String> updatedMap = Map.of(entity1.getEventClassificationId(), "2025-11-17",
				entity2.getEventClassificationId(), "2025-11-16");

		ResponseDTO responseDTO = alertServiceImpl.filterComponentByKey(headerKey, searchValue);

		assertTrue(responseDTO.isSuccess());
		Map<String, Object> data = (Map<String, Object>) responseDTO.getData();
		List<?> results = (List<?>) data.get(AlertServiceConstants.FINAL_DATA);

		assertNotNull(results);
//		assertEquals(0, results.size());
		assertTrue(results.contains("TestEvent1"));
		assertTrue(results.contains("TestEvent2"));
//		assertEquals(0, data.get(Constants.TOTAL_COUNT));

		verify(mongoTemplate).find(any(Query.class), eq(EventClassificationEntity.class));
		verify(mongoTemplate).count(any(Query.class), eq(EventClassificationEntity.class));
	}

	@Test
	void testFilterComponentByKey_GroupBy() {
		EventClassificationEntity.EventClassificationTagging tagging = new EventClassificationEntity.EventClassificationTagging();
		tagging.setGroupBy("GB1");

		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setEventClassificationTagging(tagging);

		when(mongoTemplate.find(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(List.of(entity));

		ResponseDTO dto = alertServiceImpl.filterComponentByKey(AlertServiceConstants.GROUP_BY, "GB");

		List<?> results = (List<?>) ((Map<String, Object>) dto.getData()).get(AlertServiceConstants.FINAL_DATA);

		assertEquals(1, results.size());
		assertTrue(results.contains("GB1"));
	}

	@Test
	void testFilterComponentByKey_GroupBy_WhenTaggingNull() {
		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setEventClassificationTagging(null);

		when(mongoTemplate.find(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(List.of(entity));

		ResponseDTO dto = alertServiceImpl.filterComponentByKey(AlertServiceConstants.GROUP_BY, null);

		List<?> results = (List<?>) ((Map<String, Object>) dto.getData()).get(AlertServiceConstants.FINAL_DATA);

		assertEquals(0, results.size());
	}

	@Test
	void testFilterComponentByKey_EventId() {
		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setEventClassificationId("EV123");

		when(mongoTemplate.find(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(List.of(entity));
		when(mongoTemplate.count(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(1L);

		ResponseDTO dto = alertServiceImpl.filterComponentByKey(AlertServiceConstants.EVENT_ID, "EV");

		Map<String, Object> data = (Map<String, Object>) dto.getData();
		List<?> results = (List<?>) data.get(AlertServiceConstants.FINAL_DATA);

		assertEquals(1, results.size());
		assertTrue(results.contains("EV123"));
	}

	@Test
	void testFilterComponentByKey_ORIGIN_CAPITALIZEs() {
		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setOrigin("Origin123");

		when(mongoTemplate.find(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(List.of(entity));
		when(mongoTemplate.count(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(1L);

		ResponseDTO dto = alertServiceImpl.filterComponentByKey(AlertServiceConstants.ORIGIN_CAPITALIZE, "Origin");

		Map<String, Object> data = (Map<String, Object>) dto.getData();
		List<?> results = (List<?>) data.get(AlertServiceConstants.FINAL_DATA);

		assertEquals(1, results.size());
		assertTrue(results.contains("Origin123"));
	}

	@Test
	void testGetEventClassificationList() {

		AlertFilterDTO filterDTO = new AlertFilterDTO();
		filterDTO.setPage(0);
		filterDTO.setSize(10);
		filterDTO.setSearchValue("TestSearch");
		filterDTO.setEvenId(List.of("E1"));
		filterDTO.setEventClassificationName(List.of("Name1"));
		EventClassificationEntity.BuilderMode builderMode = new EventClassificationEntity.BuilderMode();
		builderMode.setEventEntityHeaders(List.of("key", "value"));
		EventClassificationEntity entity1 = new EventClassificationEntity();
		EventClearCondition eventcondition = new EventClearCondition();
		entity1.setEventClassificationId("E1");
		entity1.setEventClassificationName("Name1");
		entity1.setOrigin("Origin1");
		entity1.setTechniques(List.of("Tech1"));
		entity1.setCreatedOn(LocalDateTime.of(2025, 11, 17, 10, 0));
		entity1.setUpdatedOn(LocalDateTime.of(2025, 11, 17, 12, 0));
		entity1.setTrigger(true);
		entity1.setId("ID1");
		entity1.setBuilderMode(builderMode);
		entity1.setEventClearCondition(eventcondition);
		List<EventClassificationEntity> entityList = List.of(entity1);

		when(mongoTemplate.find(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(entityList);
		when(mongoTemplate.count(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(1L);

		ResponseDTO response = alertServiceImpl.getEventClassificationList(filterDTO);

		assertTrue(response.isSuccess());
		Map<String, Object> responseData = (Map<String, Object>) response.getData();
		List<Map<String, Object>> list = (List<Map<String, Object>>) responseData.get("list");
		assertEquals(1, list.size());

		Map<String, Object> firstItem = list.get(0);
		assertEquals("E1", firstItem.get("eventClassificationId"));
		assertEquals("Name1", firstItem.get("eventClassificationName"));
		assertEquals("Origin1", firstItem.get("origin"));
		assertEquals(true, firstItem.get("trigger"));
	}

	@Test
	void testgetAlertById() {
		AlertDefinitionEntity alert = new AlertDefinitionEntity();
		alert.setAlertName("action");
		alert.setAlertDescription("this is alert of action");
		when(alertDefinitionRepository.findById("GBU_678GGG")).thenReturn(Optional.of(alert));
		ResponseDTO reponseDto = alertServiceImpl.getAlertById("GBU_678GGG");
		assertTrue(reponseDto.isSuccess());
	}

	@Test
	public void testGetAlertById_NotFound_ThrowsException() {

		String id = "123";
		when(alertDefinitionRepository.findById(id)).thenReturn(Optional.empty());

		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
			alertServiceImpl.getAlertById(id);
		});

		assertTrue(exception.getMessage().contains("id does not exist"));
	}

	@Test
	void testIntegrationDropdownData() {
		IntegrationInfoEntity entity1 = new IntegrationInfoEntity();
		entity1.setId("GUG_567TTG");
		entity1.setName("Integration A");

		IntegrationInfoEntity entity2 = new IntegrationInfoEntity();
		entity2.setId("VBB_278YVYV");
		entity2.setName("Integration B");

		List<IntegrationInfoEntity> mockData = Arrays.asList(entity1, entity2);

		when(integrationInfoRepository.findBySelectedIntegrationAndSchemaName("integrationName", "schemaName"))
				.thenReturn(mockData);

		ResponseDTO responseDTO = alertServiceImpl.integrationDropdownData("integrationName", "schemaName");

		assertTrue(responseDTO.isSuccess());
		assertNull(responseDTO.getErrorInfo());
		assertEquals(2, ((List<?>) responseDTO.getData()).size());
	}

	@Test
	void testworkflowTypeDropdown() {
		IntegrationMasterEntity integrationMasterEntity = new IntegrationMasterEntity();
		integrationMasterEntity.setId("GHH_45JBJB");
		integrationMasterEntity.setIntegrationName("HVybuujb");
		when(integrationMasterRepository.findByToolName("ubuuv")).thenReturn(List.of(integrationMasterEntity));
		ResponseDTO responseDTO = alertServiceImpl.workflowTypeDropdown("ubuuv");
		assertTrue(responseDTO.isSuccess());
		assertNull(responseDTO.getErrorInfo());
		assertEquals(1, ((List<?>) responseDTO.getData()).size());

	}

	@Test
	void testtimeUnitDropdown() {
		TimeUnitEntity timeunit = new TimeUnitEntity();
		timeunit.setId("GHHG_789GVV");
		timeunit.setUnit("bcbb");
		when(timeUnitRepository.findAll()).thenReturn(List.of(timeunit));
		ResponseDTO responseDTO = alertServiceImpl.timeUnitDropdown();
		assertTrue(responseDTO.isSuccess());
		assertNull(responseDTO.getErrorInfo());
	}

	@Test
	void testintegrationDropdown_Success() {
		String workflowType = "bbb";
		String tool = "buib";
		IntegrationMasterEntity integrationMasterEntity = new IntegrationMasterEntity();
		integrationMasterEntity.setIntegrationName("Actionbb");
		integrationMasterEntity.setIntegrationApi(null);
		when(integrationMasterRepository.findByIntegrationNameAndToolName(workflowType, tool))
				.thenReturn(Optional.of(integrationMasterEntity));
		ResponseDTO responseDTO = alertServiceImpl.integrationDropdown(workflowType, tool);
		assertTrue(responseDTO.isSuccess());
		assertNull(responseDTO.getErrorInfo());
	}

	@Test
	void testintegrationDropdown_Throwsexception() {
		String workflowType = "bbb";
		String tool = "buib";

		when(integrationMasterRepository.findByIntegrationNameAndToolName(workflowType, tool))
				.thenReturn(Optional.empty());
		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
			alertServiceImpl.integrationDropdown(workflowType, tool);
		});

		assertTrue(exception.getMessage().contains("Data not found."));
	}

	@Test
	public void testGetAllActionAlertTool_Success() {

		String alertAction = "SOME_ACTION";

		InegrationToolEntity entity1 = new InegrationToolEntity();
		entity1.setId("1");
		entity1.setName("Tool1");

		InegrationToolEntity entity2 = new InegrationToolEntity();
		entity2.setId("2");
		entity2.setName("Tool2");

		List<InegrationToolEntity> entities = List.of(entity1, entity2);

		DropDownDataResponseDTO dto1 = new DropDownDataResponseDTO();
		dto1.setId("1");
		dto1.setName("Tool1");

		DropDownDataResponseDTO dto2 = new DropDownDataResponseDTO();
		dto2.setId("2");
		dto2.setName("Tool2");

		when(inegrationToolRepository.findAllByAlertAction(alertAction)).thenReturn(entities);
		when(modelMapper.map(entity1, DropDownDataResponseDTO.class)).thenReturn(dto1);
		when(modelMapper.map(entity2, DropDownDataResponseDTO.class)).thenReturn(dto2);

		ResponseDTO response = alertServiceImpl.getAllActionAlertTool(alertAction);

		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
		List<DropDownDataResponseDTO> dtoList = (List<DropDownDataResponseDTO>) response.getData();
		assertEquals(2, dtoList.size());
		assertEquals("1", dtoList.get(0).getId());
		assertEquals("Tool1", dtoList.get(0).getName());
		assertEquals("2", dtoList.get(1).getId());
		assertEquals("Tool2", dtoList.get(1).getName());
		assertNull(response.getErrorInfo());
	}

	@Test
	public void testGetAllActionAlertTool_NullOrEmpty_ThrowsException() {

		CatsCustomException ex1 = assertThrows(CatsCustomException.class, () -> {
			alertServiceImpl.getAllActionAlertTool(null);
		});
		assertEquals(HttpStatus.NOT_FOUND.toString(), ex1.getErrorCode());
		assertEquals("data.does.not.exist", ex1.getErrorMsg());

		CatsCustomException ex2 = assertThrows(CatsCustomException.class, () -> {
			alertServiceImpl.getAllActionAlertTool("");
		});
		assertEquals(HttpStatus.NOT_FOUND.toString(), ex2.getErrorCode());
		assertEquals("data.does.not.exist", ex2.getErrorMsg());
	}

	@Test
	void testgetAllActionAlert() {
		ActionAlertEntity actionAlertEntity = new ActionAlertEntity();
		actionAlertEntity.setId("GHHG_789GVV");
		when(actionAlertRepository.findAll()).thenReturn(List.of(actionAlertEntity));
		ResponseDTO responseDTO = alertServiceImpl.getAllActionAlert();
		assertTrue(responseDTO.isSuccess());
		assertNull(responseDTO.getErrorInfo());
	}

	@Test
	void testGetEventClassificationQuery_Success() {
		EventClassificationIdsDTO dto = new EventClassificationIdsDTO();
		dto.setEventClassificationId(Arrays.asList("id1", "id2"));

		EventClassificationEntity entity1 = new EventClassificationEntity();
		entity1.setEventClassificationId("id1");
		EventClassificationEntity.BuilderMode builderMode1 = new EventClassificationEntity.BuilderMode();
		builderMode1.setQuery("query1");
		entity1.setBuilderMode(builderMode1);

		EventClassificationEntity entity2 = new EventClassificationEntity();
		entity2.setEventClassificationId("id2");
		EventClassificationEntity.BuilderMode builderMode2 = new EventClassificationEntity.BuilderMode();
		builderMode2.setQuery("query2");
		entity2.setBuilderMode(builderMode2);

		when(eventClassificationRepository.findByEventClassificationId("id1")).thenReturn(Optional.of(entity1));
		when(eventClassificationRepository.findByEventClassificationId("id2")).thenReturn(Optional.of(entity2));

		ResponseDTO response = alertServiceImpl.getEventClassificationQuery(dto);

		assertTrue(response.isSuccess());

		AlertQueryDTO result1 = ((List<AlertQueryDTO>) response.getData()).get(0);
		AlertQueryDTO result2 = ((List<AlertQueryDTO>) response.getData()).get(1);

		assertEquals("id1", result1.getEventClassificationId());
		assertEquals("query1", result1.getQuery());
		assertEquals("id2", result2.getEventClassificationId());
		assertEquals("query2", result2.getQuery());
	}

	@Test
	void testGetEventClassificationQuery_EmptyIds_ThrowsException() {
		EventClassificationIdsDTO dto = new EventClassificationIdsDTO();
		dto.setEventClassificationId(Collections.emptyList());

		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
			alertServiceImpl.getEventClassificationQuery(dto);
		});

	}

	@Test
	void testValidDate() throws Exception {
		Method m = AlertServiceImpl.class.getDeclaredMethod("parseDateRange", String.class);
		m.setAccessible(true);
		Date[] result = (Date[]) m.invoke(alertServiceImpl, "15/01/2024");

		assertNotNull(result);
		assertEquals(Date.from(LocalDate.of(2024, 1, 15).atStartOfDay(ZoneOffset.UTC).toInstant()), result[0]);
		assertEquals(Date.from(LocalDate.of(2024, 1, 16).atStartOfDay(ZoneOffset.UTC).minusNanos(1).toInstant()),
				result[1]);
	}

	@Test
	void testInvalidDate() throws Exception {
		Method m = AlertServiceImpl.class.getDeclaredMethod("parseDateRange", String.class);
		m.setAccessible(true);
		Date[] result = (Date[]) m.invoke(alertServiceImpl, "32/01/2024");
		assertNull(result);
	}

	@Test
	void testInvalidFormat() throws Exception {
		Method m = AlertServiceImpl.class.getDeclaredMethod("parseDateRange", String.class);
		m.setAccessible(true);
		Date[] result = (Date[]) m.invoke(alertServiceImpl, "2024-01-15");
		assertNull(result);
	}

	@Test
	void testNullInput() throws Exception {
		Method m = AlertServiceImpl.class.getDeclaredMethod("parseDateRange", String.class);
		m.setAccessible(true);
		Date[] result = (Date[]) m.invoke(alertServiceImpl, (String) null);
		assertNull(result);
	}

	@Test
	void testEmptyString() throws Exception {
		Method m = AlertServiceImpl.class.getDeclaredMethod("parseDateRange", String.class);
		m.setAccessible(true);
		Date[] result = (Date[]) m.invoke(alertServiceImpl, "");
		assertNull(result);
	}

	@Test
	void testSuccess() {
		EventClassificationIdsDTO dto = new EventClassificationIdsDTO();
		dto.setEventClassificationId(Arrays.asList("ID1", "ID2"));

		EventClearCondition c1 = new EventClearCondition();
		c1.setLogicApplied(true);
		c1.setLogic("vyvstyv");
		EventClearCondition c2 = new EventClearCondition();
		c2.setLogicApplied(true);
		c2.setLogic("OnAction");

		EventClassificationEntity e1 = mock(EventClassificationEntity.class);
		EventClassificationEntity e2 = mock(EventClassificationEntity.class);

		when(e1.getEventClearCondition()).thenReturn(c1);
		when(e2.getEventClearCondition()).thenReturn(c2);

		when(eventClassificationRepository.findByEventClassificationIdIn(dto.getEventClassificationId()))
				.thenReturn(Arrays.asList(e1, e2));

		ResponseDTO response = alertServiceImpl.getAlertClearLogic(dto);
		assertTrue(response.isSuccess());
		List<?> result = (List<?>) response.getData();
		assertEquals(2, result.size());
	}

	@Test
	void testEntitiesWithNullConditions() {
		EventClassificationIdsDTO dto = new EventClassificationIdsDTO();
		dto.setEventClassificationId(Collections.singletonList("ID1"));

		EventClassificationEntity e1 = mock(EventClassificationEntity.class);
		when(e1.getEventClearCondition()).thenReturn(null);

		when(eventClassificationRepository.findByEventClassificationIdIn(dto.getEventClassificationId()))
				.thenReturn(Collections.singletonList(e1));

		ResponseDTO response = alertServiceImpl.getAlertClearLogic(dto);
		assertTrue(response.isSuccess());
		assertNull(response.getData());
	}

	@Test
	void testEmptyIdsThrowsException() {
		EventClassificationIdsDTO dto = new EventClassificationIdsDTO();
		dto.setEventClassificationId(Collections.emptyList());

		CatsCustomException ex = assertThrows(CatsCustomException.class,
				() -> alertServiceImpl.getAlertClearLogic(dto));

	}

	@Test
	void testNullIdsThrowsException() {
		EventClassificationIdsDTO dto = new EventClassificationIdsDTO();
		dto.setEventClassificationId(null);

		CatsCustomException ex = assertThrows(CatsCustomException.class,
				() -> alertServiceImpl.getAlertClearLogic(dto));

	}

	@Test
	void testFilterComponent_ByKeyRemainingHeaders() {

		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setEventClassificationId("EVT-1");
		entity.setEventClassificationName("Test Event");
		entity.setOrigin("SYSTEM");

		EventClassificationEntity.SchemaName schema1 = new EventClassificationEntity.SchemaName();
		schema1.setSchema("SchemaA");
		schema1.setFlag(true);
		EventClassificationEntity.SchemaName schema2 = new EventClassificationEntity.SchemaName();
		schema2.setSchema("SchemaB");
		schema2.setFlag(false);
		entity.setSchemaName(List.of(schema1, schema2));

		EventClassificationEntity.EventClassificationTagging tagging = new EventClassificationEntity.EventClassificationTagging();
		tagging.setGroupBy("Group-X");
		tagging.setCategory(List.of("Category-Y"));
		tagging.setLowlevelCategory(List.of("LL-Category-Z"));
		tagging.setAssociatedSubCategory(List.of("ASC-1"));
		entity.setEventClassificationTagging(tagging);

		LocalDateTime createdDate = LocalDateTime.of(2023, 1, 1, 10, 0);
		LocalDateTime updatedDate = LocalDateTime.of(2023, 2, 1, 11, 0);
		entity.setCreatedOn(createdDate);
		entity.setUpdatedOn(updatedDate);

		List<EventClassificationEntity> mockedList = List.of(entity);

		when(mongoTemplate.find(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(mockedList);
		when(mongoTemplate.count(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(1L);

		Map<String, String> expectedValues = new HashMap<>();
		expectedValues.put(AlertServiceConstants.SCHEMA_CAPITALIZE, "SchemaA");
		expectedValues.put(AlertServiceConstants.GROUP_BY, "Group-X");
		expectedValues.put(AlertServiceConstants.CATEGORY_CAPITALIZE, "Category-Y");
		expectedValues.put(AlertServiceConstants.LOW_LEVEL_CATEGORY, "LL-Category-Z");
		expectedValues.put(AlertServiceConstants.ASSOCIATED_SUB_CATEGORY, "ASC-1");

		expectedValues.put(AlertServiceConstants.CREATED_DATE, localDateAndTime_10(createdDate));
		expectedValues.put(AlertServiceConstants.LAST_UPDATED, localDateAndTime_10(updatedDate));

		expectedValues.forEach((headerKey, expectedValue) -> {
			ResponseDTO response = alertServiceImpl.filterComponentByKey(headerKey, null);

			assertNotNull(response);
			assertTrue(response.isSuccess());
			Map<String, Object> finalData = (Map<String, Object>) response.getData();

			List<?> resultList = (List<?>) finalData.get(AlertServiceConstants.FINAL_DATA);

			assertTrue(resultList.contains(expectedValue),
					"Failed for headerKey: " + headerKey + " Expected: " + expectedValue);
		});
	}
	
	@Test
	void testFilterComponentByKey_NullSomEValues() {

		EventClassificationEntity entity = new EventClassificationEntity();
		entity.setEventClassificationName("Test Event");
		EventClassificationEntity.EventClassificationTagging tagging = new EventClassificationEntity.EventClassificationTagging();

		List<EventClassificationEntity> mockedList = List.of(entity);

		when(mongoTemplate.find(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(mockedList);
		when(mongoTemplate.count(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(1L);

		Map<String, String> expectedValues = new HashMap<>();
		expectedValues.put(AlertServiceConstants.CATEGORY_CAPITALIZE, null);
		expectedValues.put(AlertServiceConstants.LOW_LEVEL_CATEGORY, null);
		expectedValues.put(AlertServiceConstants.ASSOCIATED_SUB_CATEGORY,null);
		expectedValues.put(AlertServiceConstants.SCHEMA_CAPITALIZE, null);

		expectedValues.forEach((headerKey, expectedValue) -> {
			ResponseDTO response = alertServiceImpl.filterComponentByKey(headerKey, null);

			assertNotNull(response);
			assertTrue(response.isSuccess());
			Map<String, Object> finalData = (Map<String, Object>) response.getData();
		});
	}

	@Test
	void testSaveAlertDefinition_CreateAlert() {
		AlertDefinitionDTO dto = new AlertDefinitionDTO();
		dto.setAlertName("CreateAlert");

		AlertConfigurationDTO configuration = new AlertConfigurationDTO();
		configuration.setAlertWaitTime(123l);
		configuration.setAlertStatus(true);
		dto.setAlertConfiguration(configuration);

		dto.setDraft(false);
		AlertConfiguration configuration2 = new AlertConfiguration();
		configuration2.setAlertStatus(true);

		AlertDefinitionEntity mapped = new AlertDefinitionEntity();
		mapped.setId("HIB_123HH");
		mapped.setAlertName("CreateAlert");
		mapped.setAlertConfiguration(configuration2);
		mapped.setStatus(AlertServiceConstants.ENABLE);
		when(modelMapper.map(dto, AlertDefinitionEntity.class)).thenReturn(mapped);
		when(alertDefinitionRepository.save(mapped)).thenReturn(mapped);

		ResponseDTO response = alertServiceImpl.saveAlertDefinition(dto);

		AlertDefinitionEntity result = (AlertDefinitionEntity) response.getData();

		assertEquals("CreateAlert", result.getAlertName());
		verify(taskServiceImpl).createTask("HIB_123HH", "CreateAlert");
	}

	@Test
	void testGetEventClassificationList_getOriginAndAnotherSenerios() {

		AlertFilterDTO filterDTO = new AlertFilterDTO();
		filterDTO.setPage(0);
		filterDTO.setSize(10);
		filterDTO.setOrigin(List.of("origin1"));
		filterDTO.setSchema(List.of("schema1"));
		filterDTO.setGroupBy(List.of("group1"));
		filterDTO.setCategory(List.of("category1"));
		filterDTO.setLowLevelCategory(List.of("LLC1", "LLC2"));
		filterDTO.setAssociateSubCategory(List.of("ASC1"));
		filterDTO.setCreatedData(List.of("data1", "data2"));
		filterDTO.setLastUpdated(List.of("lu1"));
		EventClassificationEntity.BuilderMode builderMode = new EventClassificationEntity.BuilderMode();
		builderMode.setEventEntityHeaders(List.of("key", "value"));
		EventClassificationEntity entity1 = new EventClassificationEntity();
		EventClearCondition eventcondition = new EventClearCondition();
		entity1.setEventClassificationId("E1");
		entity1.setEventClassificationName("Name1");
		entity1.setOrigin("Origin1");
		entity1.setTechniques(List.of("Tech1"));
		entity1.setCreatedOn(LocalDateTime.of(2025, 11, 17, 10, 0));
		entity1.setUpdatedOn(LocalDateTime.of(2025, 11, 17, 12, 0));
		entity1.setTrigger(true);
		entity1.setId("ID1");
		entity1.setBuilderMode(builderMode);
		entity1.setEventClearCondition(eventcondition);
		List<EventClassificationEntity> entityList = List.of(entity1);

		when(mongoTemplate.find(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(entityList);
		when(mongoTemplate.count(any(Query.class), eq(EventClassificationEntity.class))).thenReturn(1L);

		ResponseDTO response = alertServiceImpl.getEventClassificationList(filterDTO);

		assertTrue(response.isSuccess());
		Map<String, Object> responseData = (Map<String, Object>) response.getData();
		List<Map<String, Object>> list = (List<Map<String, Object>>) responseData.get("list");
		assertEquals(1, list.size());

		Map<String, Object> firstItem = list.get(0);
		assertEquals("Origin1", firstItem.get("origin"));
		assertEquals(true, firstItem.get("trigger"));
	}
}
