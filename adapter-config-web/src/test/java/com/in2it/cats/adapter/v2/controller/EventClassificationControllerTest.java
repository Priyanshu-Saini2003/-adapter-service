package com.in2it.cats.adapter.v2.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.dto.QueryPreviewRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SchemaResponseDTO;
import com.in2it.cats.adapter.v2.dto.DataSuggestionDTO;
import com.in2it.cats.adapter.v2.dto.EventClassificationDTO;
import com.in2it.cats.adapter.v2.dto.FrameworkMappingDropdownDTO;
import com.in2it.cats.adapter.v2.service.EventClassificationService;

import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
public class EventClassificationControllerTest {

	@Mock
	EventClassificationService eventClassificationService;

	@InjectMocks
	EventClassificationController eventClassificationController;

	private ResponseDTO responseDTO;

	@BeforeEach
	void setUp() {
//		MockitoAnnotations.openMocks(this); // initialize mocks
		responseDTO = new ResponseDTO(true, new HashMap<>(), null);
	}

	@Test
	void testGetGlobalLevelSchemaName() {
		when(eventClassificationService.getGlobalLevelSchemaName()).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> response = eventClassificationController.getGlobalLevelSchemaName();
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testGetSignatureList() {
		when(eventClassificationService.getSignatureList()).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> response = eventClassificationController.getSignatureList(0, 10, "search");
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	void testDownloadCsvTemplate() {
	    HttpServletResponse response = mock(HttpServletResponse.class);
	    eventClassificationController.downloadCsvTemplate(response);
	    verify(eventClassificationService, times(1)).downloadCsvTemplate(response);
	}

	@Test
	void testUploadCsv() {
		MultipartFile file = mock(MultipartFile.class);
		when(eventClassificationService.uploadCsvFile(any(), anyString())).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> response = eventClassificationController.uploadCsv(file, "schema_name");
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testGetSchemaDocumentInfo() {
		SchemaResponseDTO dto = new SchemaResponseDTO("abv", 10, "xyz");
		when(eventClassificationService.getSchemaDocumentInfo(any())).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> response = eventClassificationController.getSchemaDocumentInfo(dto);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testCreateSignature() {
        List<String> eventEntityHeader=new ArrayList<>();
        eventEntityHeader.add("A");
        eventEntityHeader.add("B");

		EventClassificationDTO.SchemaName schemaName = new EventClassificationDTO.SchemaName(true, "security_event","sec_idx");

		EventClassificationDTO.BuilderMode builderMode = new EventClassificationDTO.BuilderMode("Advanced",eventEntityHeader,"SELECT * FROM data",null);

		EventClassificationDTO.EventClassificationTagging tagging = new EventClassificationDTO.EventClassificationTagging(
				List.of("Category1"), List.of("SubCategory1"), List.of("LowLevelCategory1"), List.of("EventType1"),
				"group_by_field");

		EventClassificationDTO.EventClearCondition clearCondition = new EventClassificationDTO.EventClearCondition(
				"Advanced", eventEntityHeader,"query to clear", 5, "minutes", true, "AND", true, 3, true,"as");

		List<Object> techniques = List.of("Technique1", "T1234");

		EventClassificationDTO dto = new EventClassificationDTO("event-class-id", "Test Classification",
				List.of(schemaName), builderMode, clearCondition, tagging, "MITRE_FRAMEWORK", techniques,false);

		when(eventClassificationService.createEventClassification(any())).thenReturn(responseDTO);

		ResponseEntity<ResponseDTO> response = eventClassificationController.createSignature(dto);

		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testIsSignatureExists() {
		when(eventClassificationService.isEventClassificationNameExists(anyString())).thenReturn(true);
		ResponseEntity<Boolean> response = eventClassificationController.isSignatureExists("test");
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
		assertTrue(response.getBody());
	}

	@Test
	void testFrameworkMappingWithSearch() {
		when(eventClassificationService.frameworkMappingWithSerarch(any(),any())).thenReturn(responseDTO);
		ResponseEntity<?> response = eventClassificationController.frameworkMappingWithSerarch("test","test2");
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testGetEventCategoryDropdown() {
		when(eventClassificationService.getEventCategoryDropdown()).thenReturn(responseDTO);
		ResponseEntity<?> response = eventClassificationController.getEventCategoryDropdown();
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testGetAssociatedSubcategoryDropdown() {

	    FrameworkMappingDropdownDTO dto = new FrameworkMappingDropdownDTO();
	    dto.setEventCategory(List.of("Network Security"));
	    
	    ResponseDTO responseDTO = new ResponseDTO();
	    responseDTO.setSuccess(true);
	    responseDTO.setData(List.of("SubCat1", "SubCat2"));
	    responseDTO.setErrorInfo(null);

	    when(eventClassificationService.getAssociatedSubcategoryDropdown(any())).thenReturn(responseDTO);

	    ResponseEntity<?> response =eventClassificationController.getAssociatedSubcategoryDropdown(dto);

	    assertNotNull(response);
	    assertEquals(200, response.getStatusCode().value());
	    assertEquals(responseDTO, response.getBody());

	    verify(eventClassificationService).getAssociatedSubcategoryDropdown(dto.getEventCategory());
	}


	@Test
	void testGetLowLevelCategoryDropdown() {

	    FrameworkMappingDropdownDTO dto = new FrameworkMappingDropdownDTO();
	    dto.setEventCategory(List.of("Network Security"));
	    dto.setAssociatedSubcategory(List.of("Authentication"));

	    ResponseDTO responseDTO = new ResponseDTO();
	    responseDTO.setSuccess(true);
	    responseDTO.setData(List.of("LowLevel1", "LowLevel2"));
	    responseDTO.setErrorInfo(null);

	    when(eventClassificationService.getLowLevelCategoryDropdown(any(), any())).thenReturn(responseDTO);

	    ResponseEntity<?> response = eventClassificationController.getLowLevelCategoryDropdown(dto);

	    assertNotNull(response);
	    assertEquals(200, response.getStatusCode().value());
	    assertEquals(responseDTO, response.getBody());

	    verify(eventClassificationService).getLowLevelCategoryDropdown(dto.getEventCategory(), dto.getAssociatedSubcategory());
	}


	@Test
	void testGetEventTypeDropdown() {

	    FrameworkMappingDropdownDTO dto = new FrameworkMappingDropdownDTO();
	    dto.setEventCategory(List.of("Network Security"));
	    dto.setAssociatedSubcategory(List.of("Authentication"));
	    dto.setLowLevelCategory(List.of("Login"));

	    ResponseDTO responseDTO = new ResponseDTO();
	    responseDTO.setSuccess(true);
	    responseDTO.setData(List.of("Type1", "Type2"));
	    responseDTO.setErrorInfo(null);

	    when(eventClassificationService.getEventTypeDropdown(any(), any(), any())).thenReturn(responseDTO);

	    ResponseEntity<?> response = eventClassificationController.getEventTypeDropdown(dto);

	    assertNotNull(response);
	    assertEquals(200, response.getStatusCode().value());
	    assertEquals(responseDTO, response.getBody());

	    verify(eventClassificationService).getEventTypeDropdown(dto.getEventCategory(),dto.getAssociatedSubcategory(),dto.getLowLevelCategory());
	}


	@Test
	void testEnableDisableEventClassification() {
		when(eventClassificationService.eventclassificationEnableDisable(anyString(), anyBoolean()))
				.thenReturn(responseDTO);
		ResponseEntity<?> response = eventClassificationController.eventclassificationEnableDisable("id", true);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testDeleteEventClassification() {
		when(eventClassificationService.eventclassificationDelete(anyString())).thenReturn(responseDTO);
		ResponseEntity<?> response = eventClassificationController.eventclassificationDelete("id");
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testTestAndPreview() {
		QueryPreviewRequestDTO dto = new QueryPreviewRequestDTO();
		when(eventClassificationService.testAndPreview(any(), anyInt(), anyInt())).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> response = eventClassificationController.testAndPreview(dto, 0, 10);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testGetEventClassificationList() {
		when(eventClassificationService.getEventClassificationList(any(), anyInt(), anyInt(), any()))
				.thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> response = eventClassificationController.getEventClassificationList("schema",
				"search", 0, 10);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testCloneEventClassification() {
		when(eventClassificationService.cloneEventClassification(anyString())).thenReturn(responseDTO);
		ResponseEntity<ResponseDTO> response = eventClassificationController.cloneEventClassification("id");
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}

	@Test
	void testFrameworkmappingDropdown() {

	    ResponseDTO responseDTO = new ResponseDTO();
	    responseDTO.setSuccess(true);
	    responseDTO.setData("Framework dropdown data");

	    when(eventClassificationService.frameworkMappingDropdown()).thenReturn(responseDTO);

	    ResponseEntity<ResponseDTO> response = eventClassificationController.frameworkmappingDropdown();

	    assertNotNull(response);
	    assertEquals(HttpStatus.OK, response.getStatusCode());
	    assertEquals(responseDTO, response.getBody());

	    verify(eventClassificationService).frameworkMappingDropdown();
	}

	@Test
	void testGetPipelineByEventId() {

	    String eventId = "EVT-1001";
	    int page = 0;
	    int size = 10;

	    ResponseDTO responseDTO = new ResponseDTO();
	    responseDTO.setSuccess(true);
	    responseDTO.setData("Pipeline data");

	    when(eventClassificationService.getPipelineByEventId(eventId, page, size)).thenReturn(responseDTO);

	    ResponseEntity<ResponseDTO> response =eventClassificationController.getPipelineByEventId(eventId, page, size);

	    assertNotNull(response);
	    assertEquals(200, response.getStatusCode().value());
	    assertEquals(responseDTO, response.getBody());

	    verify(eventClassificationService).getPipelineByEventId(eventId, page, size);
	}

	@Test
	void testGetTotalDocumentCountOfIndex() {

	    String indexName = "my-index";

	    ResponseDTO responseDTO = new ResponseDTO();
	    responseDTO.setSuccess(true);
	    responseDTO.setData(1500L);

	    when(eventClassificationService.getTotalDocumentCountOfIndex(indexName)).thenReturn(responseDTO);

	    ResponseEntity<ResponseDTO> response = eventClassificationController.getTotalDocumentCountOfIndex(indexName);

	    assertNotNull(response);
	    assertEquals(200, response.getStatusCode().value());
	    assertEquals(responseDTO, response.getBody());

	    verify(eventClassificationService).getTotalDocumentCountOfIndex(indexName);
	}

	@Test
	void testGetEventClassification() {

	    String id = "EVT-001";

	    ResponseDTO responseDTO = new ResponseDTO();
	    responseDTO.setSuccess(true);
	    responseDTO.setData("Classification Data");

	    when(eventClassificationService.getEventClassification(id)).thenReturn(responseDTO);

	    ResponseEntity<ResponseDTO> response = eventClassificationController.getEventClassification(id);

	    assertNotNull(response);
	    assertEquals(200, response.getStatusCode().value());
	    assertEquals(responseDTO, response.getBody());

	    verify(eventClassificationService).getEventClassification(id);
	}

	@Test
	void testNewHeaderSuggestionAndDataSuggestion() {

	    DataSuggestionDTO dto = new DataSuggestionDTO();
	    dto.setHeaderName("severity");
	    dto.setSchemaName("event_schema");

	    ResponseDTO responseDTO = new ResponseDTO();
	    responseDTO.setSuccess(true);
	    responseDTO.setData("Suggestion Added");

	    when(eventClassificationService.newHeaderSuggestionAndDataSuggestion(dto)).thenReturn(responseDTO);

	    ResponseEntity<?> response = eventClassificationController.newHeaderSuggestionAndDataSuggestion(dto);

	    assertNotNull(response);
	    assertEquals(200, response.getStatusCode().value());
	    assertEquals(responseDTO, response.getBody());

	    verify(eventClassificationService).newHeaderSuggestionAndDataSuggestion(dto);
	}


}
