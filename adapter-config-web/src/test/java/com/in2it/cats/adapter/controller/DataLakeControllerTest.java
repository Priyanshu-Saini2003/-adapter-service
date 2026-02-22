package com.in2it.cats.adapter.controller;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.HashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

import com.in2it.cats.adapter.dto.DataLakeRetentionPolicyResponseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyRequestDTO;
import com.in2it.cats.adapter.service.DataLakeService;
import com.in2it.cats.adapter.service.RetentionPolicyService;

@ExtendWith(MockitoExtension.class)
public class DataLakeControllerTest {
	
	@InjectMocks
	private DataLakeController dataLakeController;
	
	@Mock
	private DataLakeService dataLakeService;
	
	@Mock
	private RetentionPolicyService retentionPolicyService;
	
	@Test
	public void testGetdisplayMetrics() {
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(dataLakeService.getdisplayMetrics()).thenReturn(mockResponse);
		ResponseEntity<?> response = dataLakeController.getdisplayMetrics();
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testGetIndexesDetails() throws Exception {
		int page= 1;
		int size= 2;
		String searchKeyword = "SampleSearchKeyword";
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(dataLakeService.getIndexesDetails(page, size, searchKeyword)).thenReturn(mockResponse);
		ResponseEntity<?> response = dataLakeController.getIndexesDetails(page, size, searchKeyword);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testGetParticulerIndexInfo() throws Exception {
		String friendlyName = "SampleFriendlyName";
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(dataLakeService.getParticulerIndexInfo(friendlyName)).thenReturn(mockResponse);
		ResponseEntity<?> response = dataLakeController.getParticulerIndexInfo(friendlyName);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testGetConfigProtocol() throws Exception {
		String connectionId = "SampleConnectionId";
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(dataLakeService.getConfigProtocol(connectionId)).thenReturn(mockResponse);
		ResponseEntity<?> response = dataLakeController.getConfigProtocol(connectionId);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testGetDataLakeOverview() throws Exception {
		String dataLakeType = "SampleDataLakeType";
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(dataLakeService.getDataLakeOverview(dataLakeType)).thenReturn(mockResponse);
		ResponseEntity<?> response = dataLakeController.getDataLakeOverview(dataLakeType);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testCreateAndUpdateRetentionPolicy() throws Exception {
		RetentionPolicyRequestDTO retentionPolicyRequestDTO= new RetentionPolicyRequestDTO();
		retentionPolicyRequestDTO.setDataLakeId("SampleDataLakeId");
		when(retentionPolicyService.createAndUpdateRetentionPolicy(retentionPolicyRequestDTO)).thenReturn("Retention Policy updated sucessfully");
		ResponseEntity<?> response = dataLakeController.createAndUpdateRetentionPolicy(retentionPolicyRequestDTO);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testGetRetentionPolicyByDataLakeId() throws Exception {
		String dataLakeId = "SampleDataLakeId";
		ResponseDTO mockResponse = new ResponseDTO(true, new DataLakeRetentionPolicyResponseDTO(), null);
		when(dataLakeService.getRetentionPolicyByDataLakeId(dataLakeId)).thenReturn(mockResponse);
		ResponseEntity<?> response = dataLakeController.getRetentionPolicyByDataLakeId(dataLakeId);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
}
