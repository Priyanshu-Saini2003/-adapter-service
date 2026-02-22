package com.in2it.cats.adapter.v2.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.adapter.dto.AlertFilterDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.AlertDefinitionDTO;
import com.in2it.cats.adapter.v2.dto.EventClassificationIdsDTO;
import com.in2it.cats.adapter.v2.service.AlertService;

@ExtendWith(MockitoExtension.class)
public class AlertControllerTest {

	@Mock
	private AlertService alertservice;

	@InjectMocks
	private AlertController alertController;

	@Test
	public void testfilterHeadersAndValues_Success() {
		String key = "severity";
		String searchValue = "high";
		List<String> getList = List.of(key, searchValue);
		when(alertservice.filterComponentByKey(key, searchValue)).thenReturn(new ResponseDTO(true, getList, null));
		ResponseEntity<?> response = alertController.filterHeadersAndValues(key, searchValue);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).filterComponentByKey(key, searchValue);
	}

	@Test
	public void testfilterHeadersAndValues_EmpityHeaderandValues() {
		when(alertservice.filterComponentByKey("", "")).thenReturn(new ResponseDTO(true, List.of(), null));
		ResponseEntity<?> response = alertController.filterHeadersAndValues("", "");
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).filterComponentByKey("", "");

	}

	@Test
	public void testfilterHeaders_Success() {
		List<String> listfilterheader = List.of("efvhv", "jfveuv", "iwbfibw");
		when(alertservice.getAvailableFilterKeysWithCounts()).thenReturn(new ResponseDTO(true, listfilterheader, null));
		ResponseEntity<?> response = alertController.filterHeaders();
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).getAvailableFilterKeysWithCounts();
	}

	@Test
	public void testfilterHeaders_EmpityHeaders() {
		when(alertservice.getAvailableFilterKeysWithCounts()).thenReturn(new ResponseDTO(true, List.of(), null));
		ResponseEntity<?> response = alertController.filterHeaders();
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).getAvailableFilterKeysWithCounts();
	}

	@Test
	public void testgetEventClassificationQuery_Seccess() {
		List<String> eventqueryList = List.of("abs", "vvwyvy", "jcv");
		EventClassificationIdsDTO eventclass = new EventClassificationIdsDTO();
		eventclass.setEventClassificationId(eventqueryList);
		when(alertservice.getEventClassificationQuery(eventclass)).thenReturn(new ResponseDTO(true, List.of(), null));
		ResponseEntity<?> response = alertController.getEventClassificationQuery(eventclass);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).getEventClassificationQuery(eventclass);
	}

	@Test
	public void testgetAllActionAlert() {
		List<String> listgetaction = List.of("jcjbb", "ifnien", "ifien");
		when(alertservice.getAllActionAlert()).thenReturn(new ResponseDTO(true, listgetaction, null));
		ResponseEntity<?> response = alertController.getAllActionAlert();
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).getAllActionAlert();
	}

	@Test
	public void testgetAllActionAlertTool() {
		String tem = "cdy";
		List<String> listgetalerttool = List.of("gdf", "xyz");
		when(alertservice.getAllActionAlertTool(tem)).thenReturn(new ResponseDTO(true, listgetalerttool, null));
		ResponseEntity<?> response = alertController.getAllActionAlertTool(tem);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).getAllActionAlertTool(tem);
	}

	@Test
	public void testsaveAlertDefinition() {
		AlertDefinitionDTO alert = new AlertDefinitionDTO();
		alert.setAlertName("action");
		alert.setAlertDescription("this is action alert");
		when(alertservice.saveAlertDefinition(alert)).thenReturn(new ResponseDTO(true, List.of("action alert"), null));
		ResponseEntity<?> response = alertController.saveAlertDefinition(alert);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).saveAlertDefinition(alert);

	}

	@Test
	public void testeventClassificationList() {
		AlertFilterDTO alertFilterDTO = new AlertFilterDTO();
		alertFilterDTO.setEventClassificationName(List.of("bcsb", "dfghjk"));
		when(alertservice.getEventClassificationList(alertFilterDTO))
				.thenReturn(new ResponseDTO(true, List.of("action alert"), null));
		ResponseEntity<?> response = alertController.eventClassificationList(alertFilterDTO);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).getEventClassificationList(alertFilterDTO);

	}

	@Test
	public void testcheckUniqueAlertName() {
		when(alertservice.checkUniqueAlertName("walk")).thenReturn(new ResponseDTO(true, List.of("bjk", "ghj"), null));
		ResponseEntity<?> response = alertController.checkUniqueAlertName("walk");
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).checkUniqueAlertName("walk");
	}

	@Test
	public void testalertClearLogic() {
		EventClassificationIdsDTO eventclasfidto = new EventClassificationIdsDTO();
		when(alertservice.getAlertClearLogic(eventclasfidto))
				.thenReturn(new ResponseDTO(true, List.of("wrth", "fgjkl"), null));
		ResponseEntity<?> response = alertController.alertClearLogic(eventclasfidto);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).getAlertClearLogic(eventclasfidto);
	}

	@Test
	public void testalertDefinitions() {
		when(alertservice.getAlertDefinition(0, 10, "yvyvyvkl"))
				.thenReturn(new ResponseDTO(true, List.of("wwghj", "vfdse"), null));
		ResponseEntity<?> response = alertController.alertDefinitions(0, 10, "yvyvyvkl");
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).getAlertDefinition(0, 10, "yvyvyvkl");
	}

	@Test
	public void testtimeUnitDropdown() {
		when(alertservice.timeUnitDropdown()).thenReturn(new ResponseDTO(true, List.of("yhvv", "wrew"), null));
		ResponseEntity<ResponseDTO> response = alertController.timeUnitDropdown();
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).timeUnitDropdown();
	}

	@Test
	public void testintegrationDropdown() {
		String tool = "jcjb";
		String workflowType = "dgdg";
		when(alertservice.integrationDropdown(workflowType, tool))
				.thenReturn(new ResponseDTO(true, List.of("eeer", "ukyj"), null));
		ResponseEntity<ResponseDTO> response = alertController.integrationDropdown(tool, workflowType);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).integrationDropdown(workflowType, tool);
	}

	@Test
	public void testworkflowTypeDropdown() {
		String tool = "jcjb";
		when(alertservice.workflowTypeDropdown(tool))
				.thenReturn(new ResponseDTO(true, List.of("fhbf", "jfbejb"), null));
		ResponseEntity<ResponseDTO> response = alertController.workflowTypeDropdown(tool);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).workflowTypeDropdown(tool);
	}

	@Test
	public void testintegrationDropdownData() {
		String integrationName = "integration1";
		String schemaName = "schema1";
		when(alertservice.integrationDropdownData(integrationName, schemaName))
				.thenReturn(new ResponseDTO(true, List.of("vgew", "keqf"), null));
		ResponseEntity<ResponseDTO> response = alertController.integrationDropdownData(integrationName, schemaName);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).integrationDropdownData(integrationName, schemaName);
	}

	@Test
	public void testgetAlertById() {
		String id = "DLK_123_bjj";
		when(alertservice.getAlertById(id)).thenReturn(new ResponseDTO(true, List.of("uubu", "nwnno"), null));
		ResponseEntity<ResponseDTO> response = alertController.getAlertById(id);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(alertservice, times(1)).getAlertById(id);
	}
}
