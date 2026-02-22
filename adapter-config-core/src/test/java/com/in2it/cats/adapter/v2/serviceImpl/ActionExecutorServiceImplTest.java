package com.in2it.cats.adapter.v2.serviceImpl;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;

import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.DocWriteResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.bytes.BytesArray;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.client.AdaptorFeign;
import com.in2it.cats.adapter.client.IProcessFeignClient;
import com.in2it.cats.adapter.constantData.ActionExecutorServiceConstants;
import com.in2it.cats.adapter.dto.OpenTicketRequestDTO;
import com.in2it.cats.adapter.dto.OpenTicketRequestDTO.IntegrationTag;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.WorkflowRequestDTO;
import com.in2it.cats.adapter.entity.IntegrationEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.IServeMapperEntity;
import com.in2it.cats.adapter.repo.IntegrationEntityRepository;
import com.in2it.cats.adapter.repo.v2.AlertDefinitionRepository;
import com.in2it.cats.adapter.repo.v2.IServeMapperRepository;
import com.in2it.cats.adapter.repo.v2.IntegrationInfoRepository;
import com.in2it.cats.adapter.v2.entity.AlertDefinitionEntity;
import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity;
import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity.APIInfo;
import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity.HeaderIntegration;
import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity.SchemaHeaderMapping;

@ExtendWith(MockitoExtension.class)
public class ActionExecutorServiceImplTest {
	@InjectMocks
	private ActionExecutorServiceImpl actionExecutorServiceImpl;
	@Mock
	private IntegrationInfoRepository integrationInfoRepository;
	@Mock
	private IServeMapperRepository iServeMapperRepository;
	@Mock
	private RestHighLevelClient restHighLevelClient;
	@Mock
	private AdaptorFeign adaptorFeign;
	@Mock
	private ObjectMapper objectMapper;
	@Mock
    private IProcessFeignClient iProcessFeignClient;
	@Mock
    private AlertDefinitionRepository alertDefinitionRepository;
    @Mock
    private IntegrationEntityRepository integrationEntityRepository;

	@Test
	void testextractRefFromMap() {
		Map<String, Object> response = new HashMap<>();

		actionExecutorServiceImpl.extractRefFromMap(response);

		Map<String, Object> fieldsMap = new HashMap<>();
		fieldsMap.put(ActionExecutorServiceConstants.REFERENCE, "reference");

		Map<String, Object> incidentData = new HashMap<>();
		incidentData.put(ActionExecutorServiceConstants.FIELDS, fieldsMap);

		Map<String, Object> objectsMap = new HashMap<>();
		objectsMap.put("firstObject", incidentData);

		response.put(ActionExecutorServiceConstants.OBJECTS, objectsMap);

		String result = actionExecutorServiceImpl.extractRefFromMap(response);

//		assertEquals("reference", result);
	}

	@Test
	void testreplaceCurlyBrackets() {
		String input = "Hello {key}";
		Map<String, Object> map = new HashMap<>();
		map.put("key", "value");
		Matcher match = mock(Matcher.class);
		String result = actionExecutorServiceImpl.replaceCurlyBrackets(input, map);
		assertEquals("Hello value", result);

	}

	@Test
	void openTicket2() throws Exception {

		OpenTicketRequestDTO opendto = new OpenTicketRequestDTO();
		opendto.setAlertId("alert_id");
		IntegrationTag integration = new IntegrationTag();
		integration.setId("integra_id");
		opendto.setIntegrationTag(integration);

		Map<String, Object> sourceMap = new HashMap<>();
		SearchHit searchHit = mock(SearchHit.class);
		when(searchHit.getSourceAsMap()).thenReturn(sourceMap);

		SearchHits searchHits = mock(SearchHits.class);
		when(searchHits.getHits()).thenReturn(new SearchHit[] { searchHit });

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits()).thenReturn(searchHits);
		when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(searchResponse);

		HeaderIntegration headerIntegration = new HeaderIntegration();
		headerIntegration.setIntegratedHeader(ActionExecutorServiceConstants.TITLE);
		headerIntegration.setSelectedHeader("Sample Title");

		SchemaHeaderMapping schemaHeaderMapping = new SchemaHeaderMapping();
		schemaHeaderMapping.setHeaderIntegrations(List.of(headerIntegration));

		IntegrationInfoEntity infoEntity = new IntegrationInfoEntity();
		infoEntity.setSchemaHeaderMappings(List.of(schemaHeaderMapping));
		when(integrationInfoRepository.findById("integra_id")).thenReturn(Optional.of(infoEntity));

		IServeMapperEntity iserveMapper = new IServeMapperEntity();

		iserveMapper.setAuthorization("auth-token");
		iserveMapper.setOperation("op");

		iserveMapper.setOrigin("origin");
		iserveMapper.setAvailability("availability");

		iserveMapper.setVersion("1.0");
		iserveMapper.setCookie("cookie");

		Map<String, Object> iserveMasterMap = Map.of(ActionExecutorServiceConstants.VERSION, "1.0",
				ActionExecutorServiceConstants.COOKIE, "cookie", ActionExecutorServiceConstants.AUTHORIZATION,
				"auth-token");
		when(objectMapper.convertValue(iserveMapper, Map.class)).thenReturn(iserveMasterMap);

		UpdateResponse mockUpdateResponse = mock(UpdateResponse.class);
		when(mockUpdateResponse.getResult()).thenReturn(DocWriteResponse.Result.UPDATED);

		when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(mockUpdateResponse);

		when(iServeMapperRepository.findAll()).thenReturn(List.of(iserveMapper));

		Map<String, Object> response = new HashMap<>();

		actionExecutorServiceImpl.extractRefFromMap(response);

		Map<String, Object> fieldsMap = new HashMap<>();
		fieldsMap.put(ActionExecutorServiceConstants.REFERENCE, "reference");

		Map<String, Object> incidentData = new HashMap<>();
		incidentData.put(ActionExecutorServiceConstants.FIELDS, fieldsMap);

		Map<String, Object> objectsMap = new HashMap<>();
		objectsMap.put("firstObject", incidentData);

		response.put(ActionExecutorServiceConstants.OBJECTS, objectsMap);
		when(adaptorFeign.createIncidentV2(anyString(), anyString(), anyFloat(), anyString())).thenReturn(response);

		ResponseDTO responseDTO = actionExecutorServiceImpl.openTicket(opendto);

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());

		verify(restHighLevelClient).search(any(SearchRequest.class), eq(RequestOptions.DEFAULT));
	}
	
	@Test
	void testExtractRefFromMap_fieldsMapIsNull() {
	    Map<String, Object> incidentData = new HashMap<>();
	    Map<String, Object> objectsMap = new HashMap<>();
	    objectsMap.put("anyObject", incidentData);
	    Map<String, Object> response = new HashMap<>();
	    response.put(ActionExecutorServiceConstants.OBJECTS, objectsMap);
	    String result = ActionExecutorServiceImpl.extractRefFromMap(response);
	    assertNull(result);
	}
	
	@Test
	void testOpenTicket_mergeFunction_shouldKeepExistingValue() throws Exception {
	    OpenTicketRequestDTO openDto = new OpenTicketRequestDTO();
	    openDto.setAlertId("alert_id");

	    IntegrationTag integration = new IntegrationTag();
	    integration.setId("integra_id");
	    openDto.setIntegrationTag(integration);

	    Map<String, Object> sourceMap = new HashMap<>();

	    SearchHit searchHit = mock(SearchHit.class);
	    when(searchHit.getSourceAsMap()).thenReturn(sourceMap);
	    when(searchHit.getIndex()).thenReturn("alerts");
	    when(searchHit.getId()).thenReturn("doc-id");

	    SearchHits searchHits = mock(SearchHits.class);
	    when(searchHits.getHits()).thenReturn(new SearchHit[]{searchHit});

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(searchHits);

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    HeaderIntegration hi1 = new HeaderIntegration();
	    hi1.setIntegratedHeader(ActionExecutorServiceConstants.TITLE);
	    hi1.setSelectedHeader("FIRST_TITLE");

	    HeaderIntegration hi2 = new HeaderIntegration();
	    hi2.setIntegratedHeader(ActionExecutorServiceConstants.TITLE); // SAME KEY
	    hi2.setSelectedHeader("SECOND_TITLE");

	    SchemaHeaderMapping schemaHeaderMapping = new SchemaHeaderMapping();
	    schemaHeaderMapping.setHeaderIntegrations(List.of(hi1, hi2));

	    IntegrationInfoEntity infoEntity = new IntegrationInfoEntity();
	    infoEntity.setSchemaHeaderMappings(List.of(schemaHeaderMapping));

	    when(integrationInfoRepository.findById("integra_id"))
	            .thenReturn(Optional.of(infoEntity));

	    IServeMapperEntity iserveMapper = new IServeMapperEntity();
	    iserveMapper.setAuthorization("auth");
	    iserveMapper.setCookie("cookie");
	    iserveMapper.setVersion("1.0");

	    when(iServeMapperRepository.findAll()).thenReturn(List.of(iserveMapper));

	    Map<String, Object> iserveMasterMap = new HashMap<>();
	    iserveMasterMap.put(ActionExecutorServiceConstants.VERSION, "1.0");
	    iserveMasterMap.put(ActionExecutorServiceConstants.COOKIE, "cookie");
	    iserveMasterMap.put(ActionExecutorServiceConstants.AUTHORIZATION, "auth");
	    iserveMasterMap.put(ActionExecutorServiceConstants.OPERATION, "op");
	    iserveMasterMap.put(ActionExecutorServiceConstants.CLASS_NAME, "class");
	    iserveMasterMap.put(ActionExecutorServiceConstants.OUTPUT_FIELDS, List.of("ref"));
	    iserveMasterMap.put(ActionExecutorServiceConstants.ORG_ID, "org");
	    iserveMasterMap.put(ActionExecutorServiceConstants.CALLER_ID, "caller");
	    iserveMasterMap.put(ActionExecutorServiceConstants.ORIGIN, "origin");
	    iserveMasterMap.put(ActionExecutorServiceConstants.GROUP, "group");
	    iserveMasterMap.put(ActionExecutorServiceConstants.AVAILABILITY, "avail");
	    iserveMasterMap.put(ActionExecutorServiceConstants.FUNCTIONAL_CI_ID, "ci");

	    when(objectMapper.convertValue(any(), eq(Map.class)))
	            .thenReturn(iserveMasterMap);

	    lenient().when(objectMapper.writeValueAsString(any()))
	            .thenReturn("{}");

	    Map<String, Object> fieldsMap = new HashMap<>();
	    fieldsMap.put(ActionExecutorServiceConstants.REFERENCE, "TICKET-123");

	    Map<String, Object> incidentData = new HashMap<>();
	    incidentData.put(ActionExecutorServiceConstants.FIELDS, fieldsMap);

	    Map<String, Object> objectsMap = new HashMap<>();
	    objectsMap.put("obj", incidentData);

	    Map<String, Object> feignResponse = new HashMap<>();
	    feignResponse.put(ActionExecutorServiceConstants.OBJECTS, objectsMap);

	    when(adaptorFeign.createIncidentV2(anyString(), anyString(), anyFloat(), anyString()))
	            .thenReturn(feignResponse);

	    UpdateResponse updateResponse = mock(UpdateResponse.class);
	    when(updateResponse.getResult()).thenReturn(DocWriteResponse.Result.UPDATED);

	    when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(updateResponse);

	    ResponseDTO responseDTO = actionExecutorServiceImpl.openTicket(openDto);

	    assertNotNull(responseDTO);
	    assertTrue(responseDTO.isSuccess());

	    Map<?, ?> data = (Map<?, ?>) responseDTO.getData();
	    assertEquals("TICKET-123", data.get(ActionExecutorServiceConstants.TICKET_ID));

	}
	
	@Test
	void testUpdateAlert_catchBlock() throws Exception {
	    SearchHit hit = mock(SearchHit.class);
	    when(hit.getIndex()).thenReturn("alerts_index");
	    when(hit.getId()).thenReturn("alert_id");

	    SearchHits hits = mock(SearchHits.class);
	    when(hits.getHits()).thenReturn(new SearchHit[]{hit});

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(hits);

	    Map<String, Object> alert = new HashMap<>();
	    alert.put("key", "value");

	    when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("Mock IO Exception"));

	    boolean exceptionThrown = false;
	    try {
	        Method method = ActionExecutorServiceImpl.class.getDeclaredMethod("updateAlert", SearchResponse.class, Map.class);
	        method.setAccessible(true);
	        method.invoke(actionExecutorServiceImpl, searchResponse, alert);
	    } catch (InvocationTargetException e) {
	        assertTrue(e.getCause() instanceof CatsCustomException);
	        CatsCustomException catsEx = (CatsCustomException) e.getCause();
	        assertEquals("failure.update.index.document", catsEx.getErrorMsg());
	        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), catsEx.getErrorCode());
	        exceptionThrown = true;
	    }

	    assertTrue(exceptionThrown, "CatsCustomException should be thrown");
	}
	
	@Test
    void testGetAlertDetails_catchBlock() throws Exception {
        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new IOException("Mock IO Exception"));

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            actionExecutorServiceImpl.getAlertDetails("ALERT-123");
        });

        assertEquals("failure.update.index.document", exception.getErrorMsg());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
        assertTrue(exception.getCause() instanceof IOException);
        assertEquals("Mock IO Exception", exception.getCause().getMessage());
    }

	@Test
	void testTriggerWorkflowWithRunbookId_success() throws Exception {
	    String alertId = "ALERT-1";
	    String runbookId = "RUN-1";
	    String integrationId = "XYZ---INT-1";

	    Map<String, Object> alertMap = new HashMap<>();
	    alertMap.put("ticketId", "TICKET-123");
	    alertMap.put(ActionExecutorServiceConstants.SCHEMA_NAME, "TestSchema");

	    SearchHit hit = new SearchHit(1);
	    hit.sourceRef(new BytesArray("{\"ticketId\":\"TICKET-123\",\"schemaName\":\"TestSchema\"}"));

	    TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
	    SearchHits hits = new SearchHits(new SearchHit[]{hit}, totalHits, 1.0f);

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(hits);

	    ActionExecutorServiceImpl serviceSpy = spy(actionExecutorServiceImpl);
	    doReturn(searchResponse).when(serviceSpy).getAlertDetails(alertId);

	    IntegrationInfoEntity.HeaderIntegration hi1 = new IntegrationInfoEntity.HeaderIntegration();
	    hi1.setIntegratedHeader(ActionExecutorServiceConstants.OPERATION);
	    hi1.setSelectedHeader("op");

	    IntegrationInfoEntity.HeaderIntegration hi2 = new IntegrationInfoEntity.HeaderIntegration();
	    hi2.setIntegratedHeader(ActionExecutorServiceConstants.USER);
	    hi2.setSelectedHeader("usr");

	    IntegrationInfoEntity.HeaderIntegration hi3 = new IntegrationInfoEntity.HeaderIntegration();
	    hi3.setIntegratedHeader(ActionExecutorServiceConstants.REASON);
	    hi3.setSelectedHeader("rsn");

	    IntegrationInfoEntity.SchemaHeaderMapping shm = new IntegrationInfoEntity.SchemaHeaderMapping();
	    shm.setSchemaName("TestSchema");
	    shm.setHeaderIntegrations(List.of(hi1, hi2, hi3));

	    IntegrationInfoEntity integrationInfo = new IntegrationInfoEntity();
	    integrationInfo.setSchemaHeaderMappings(List.of(shm));
	    integrationInfo.setRunbook(true);

	    APIInfo apiInfo = new APIInfo();
	    apiInfo.setWorkflow("TestWorkflow");
	    integrationInfo.setApiInfo(apiInfo);

	    when(integrationInfoRepository.findById("INT-1"))
	            .thenReturn(Optional.of(integrationInfo));

	    IServeMapperEntity mapper = new IServeMapperEntity();
	    mapper.setIprocess_version("1.0");
	    mapper.setIprocess_priority(5);
	    when(iServeMapperRepository.findAll()).thenReturn(List.of(mapper));

	    IntegrationEntity integrationEntity = new IntegrationEntity();
	    integrationEntity.setTicketId("TICKET-123");
	    lenient().when(integrationEntityRepository.findByRef("TICKET-123")).thenReturn(Optional.of(integrationEntity));

	    ResponseEntity<String> feignResponse = ResponseEntity.ok("WORKFLOW-EXECUTED");
	    when(iProcessFeignClient.triggerWorkflow(any(WorkflowRequestDTO.class), anyString(), anyString()))
	            .thenReturn(feignResponse);
		UpdateResponse mockUpdateResponse = mock(UpdateResponse.class);
		when(mockUpdateResponse.getResult()).thenReturn(DocWriteResponse.Result.UPDATED);
		when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT)))
				.thenReturn(mockUpdateResponse);

	    ResponseDTO response = serviceSpy.triggerWorkflowWithRunbookId(alertId, runbookId, integrationId);

	    assertNotNull(response);
	    assertTrue(response.isSuccess());
	    assertEquals("WORKFLOW-EXECUTED", response.getData());
	}


    @Test
    void testTriggerWorkflowWithRunbookId_invalidIntegration() {
        String alertId = "ALERT-1";
        String runbookId = "RUN-1";
        String integrationId = "XYZ---INT-2";

        Map<String, Object> alertMap = new HashMap<>();
        alertMap.put("ticketId", "TICKET-123");
        alertMap.put("schemaName", "SCHEMA-1");

        SearchHit hit = mock(SearchHit.class);
        when(hit.getSourceAsMap()).thenReturn(alertMap);
        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(new SearchHit[]{hit});
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(hits);

        ActionExecutorServiceImpl serviceSpy = spy(actionExecutorServiceImpl);
        doReturn(searchResponse).when(serviceSpy).getAlertDetails(alertId);

        when(integrationInfoRepository.findById("INT-2")).thenReturn(Optional.empty());

        CatsCustomException ex = assertThrows(CatsCustomException.class, () ->
                serviceSpy.triggerWorkflowWithRunbookId(alertId, runbookId, integrationId)
        );

        assertEquals("data.does.not.exist", ex.getErrorMsg());
        assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
    }

    @Test
    void testTriggerWorkflowWithRunbookId_nonRunbookIntegration() {
        String alertId = "ALERT-1";
        String runbookId = "RUN-1";
        String integrationId = "XYZ---INT-3";

        Map<String, Object> alertMap = new HashMap<>();
        alertMap.put("ticketId", "TICKET-123");
        alertMap.put("schemaName", "SCHEMA-1");

        SearchHit hit = mock(SearchHit.class);
        when(hit.getSourceAsMap()).thenReturn(alertMap);
        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(new SearchHit[]{hit});
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(hits);

        ActionExecutorServiceImpl serviceSpy = spy(actionExecutorServiceImpl);
        doReturn(searchResponse).when(serviceSpy).getAlertDetails(alertId);

        IntegrationInfoEntity integrationInfo = new IntegrationInfoEntity();
        integrationInfo.setRunbook(false);
        when(integrationInfoRepository.findById("INT-3")).thenReturn(Optional.of(integrationInfo));

        CatsCustomException ex = assertThrows(CatsCustomException.class, () ->
                serviceSpy.triggerWorkflowWithRunbookId(alertId, runbookId, integrationId)
        );

        assertEquals("invalid.request.parameters", ex.getErrorMsg());
        assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
    }

    @Test
    void testTriggerWorkflowWithRunbookId_missingSchema() {
        String alertId = "ALERT-1";
        String runbookId = "RUN-1";
        String integrationId = "XYZ---INT-4";

        Map<String, Object> alertMap = new HashMap<>();
        alertMap.put("ticketId", "TICKET-123");

        SearchHit hit = mock(SearchHit.class);
        when(hit.getSourceAsMap()).thenReturn(alertMap);
        SearchHits hits = mock(SearchHits.class);
        when(hits.getHits()).thenReturn(new SearchHit[]{hit});
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(hits);

        ActionExecutorServiceImpl serviceSpy = spy(actionExecutorServiceImpl);
        doReturn(searchResponse).when(serviceSpy).getAlertDetails(alertId);

        IntegrationInfoEntity integrationInfo = new IntegrationInfoEntity();
        integrationInfo.setRunbook(true);
        when(integrationInfoRepository.findById("INT-4")).thenReturn(Optional.of(integrationInfo));

        CatsCustomException ex = assertThrows(CatsCustomException.class, () ->
                serviceSpy.triggerWorkflowWithRunbookId(alertId, runbookId, integrationId)
        );

        assertEquals("iterate.response.index", ex.getErrorMsg());
        assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
    }
    
    @Test
    void testOpenTicketByAlertId_success() throws Exception {
        String alertId = "ALERT-1";
        String ticketIdGenerated = "TICKET-123";

        Map<String, Object> alertMap = new HashMap<>();
        alertMap.put("alertName", "TestAlert");
		alertMap.put("incidentCount", 3);
        alertMap.put(ActionExecutorServiceConstants.TICKET_ID, null); // No ticket exists

        SearchHit hit = new SearchHit(1);
        hit.sourceRef(new BytesArray("{\"alertName\":\"TestAlert\"}"));

        TotalHits totalHits = new TotalHits(1, TotalHits.Relation.EQUAL_TO);
        SearchHits hits = new SearchHits(new SearchHit[]{hit}, totalHits, 1.0f);

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(hits);

        when(actionExecutorServiceImpl.getAlertDetails(alertId)).thenReturn(searchResponse);

        AlertDefinitionEntity alertDefinition = new AlertDefinitionEntity();
        alertDefinition.setAlertName("TestAlert");

        AlertDefinitionEntity.AlertConfiguration config = new AlertDefinitionEntity.AlertConfiguration();
        config.setServiceId(101);
        config.setSubServiceId(202);
        alertDefinition.setAlertConfiguration(config);

        AlertDefinitionEntity.AlertAction action = new AlertDefinitionEntity.AlertAction();
        action.setTool("iServe");
        action.setIntegrationDataId("INT-1");
        alertDefinition.setAlertActions(List.of(action));

        when(alertDefinitionRepository.findByAlertName("TestAlert"))
                .thenReturn(Optional.of(alertDefinition));

        IntegrationInfoEntity.HeaderIntegration hi = new IntegrationInfoEntity.HeaderIntegration();
        hi.setIntegratedHeader(ActionExecutorServiceConstants.COMMENT);
        hi.setSelectedHeader("comment");

        IntegrationInfoEntity.SchemaHeaderMapping shm = new IntegrationInfoEntity.SchemaHeaderMapping();
        shm.setHeaderIntegrations(List.of(hi));

        IntegrationInfoEntity integrationInfo = new IntegrationInfoEntity();
        integrationInfo.setSchemaHeaderMappings(List.of(shm));

        when(integrationInfoRepository.findById("INT-1")).thenReturn(Optional.of(integrationInfo));

        IServeMapperEntity mapper = new IServeMapperEntity();
        mapper.setIprocess_version("1.0");
        mapper.setIprocess_priority(5);
        mapper.setAuthorization("auth");
        mapper.setCookie("cookie");
        mapper.setOperation("op");
        mapper.setClass_name("cls");
        mapper.setOutput_fields("out");
        mapper.setOrg_id(1);
        mapper.setCaller_id(2);
        mapper.setOrigin("origin");
        mapper.setAvailability("avail");
        mapper.setVendor_reference_number("vendor");
        mapper.setGroup(1);
        mapper.setFunctionalci_id(101);

        when(iServeMapperRepository.findAll()).thenReturn(List.of(mapper));
        when(objectMapper.convertValue(any(), eq(Map.class))).thenReturn(Map.of(
                ActionExecutorServiceConstants.AUTHORIZATION, "auth",
                ActionExecutorServiceConstants.COOKIE, "cookie",
                ActionExecutorServiceConstants.VERSION, "1.0"
        ));

        Map<String, Object> feignResponse = Map.of(
                ActionExecutorServiceConstants.OBJECTS,
                Map.of("0", Map.of(
                        ActionExecutorServiceConstants.FIELDS,
                        Map.of(ActionExecutorServiceConstants.REFERENCE, ticketIdGenerated)
                ))
        );
        when(adaptorFeign.createIncidentV2(anyString(), anyString(), anyFloat(), anyString()))
                .thenReturn(feignResponse);
        
        UpdateResponse mockUpdateResponse = mock(UpdateResponse.class);
        when(mockUpdateResponse.getResult()).thenReturn(DocWriteResponse.Result.UPDATED);
        when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(mockUpdateResponse);

        Method updateAlertMethod = ActionExecutorServiceImpl.class
                .getDeclaredMethod("updateAlert", SearchResponse.class, Map.class);
        updateAlertMethod.setAccessible(true);

        ResponseDTO response = actionExecutorServiceImpl.openTicketByAlertId(alertId);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals(ticketIdGenerated, data.get(ActionExecutorServiceConstants.TICKET_ID));
        assertEquals(ActionExecutorServiceConstants.TICKET_CREATED_SUCCESSFULLY, data.get(ActionExecutorServiceConstants.MESSAGE));
    }
    
}
