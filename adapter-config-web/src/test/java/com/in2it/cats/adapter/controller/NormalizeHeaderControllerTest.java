package com.in2it.cats.adapter.controller;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ContextConfiguration;

import com.in2it.cats.adapter.dto.DataWarehousePreviewDTO;
import com.in2it.cats.adapter.dto.NormalizeHeaderDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.service.NormalizeHeaderService;

@ExtendWith(MockitoExtension.class)
public class NormalizeHeaderControllerTest {

	@InjectMocks
	NormalizeHeaderController normalizeHeaderController;
	@Mock
	NormalizeHeaderService normalizeHeaderService;
	
	@Test
	public void testSaveNormalizeHeader() {
		NormalizeHeaderDTO normalizeHeaderDTO = new NormalizeHeaderDTO();
		normalizeHeaderDTO.setId("SampleId");
        ResponseEntity<ResponseDTO> response = normalizeHeaderController.saveNormalizeHeader(normalizeHeaderDTO);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
	}
	
	@Test
	public void testGetNormalizeDataTypeDropdown() {
		String type = "SampleType";
		ResponseDTO mockedResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(normalizeHeaderService.getNormalizeDataTypeDropdown(type)).thenReturn(mockedResponse);
		ResponseEntity<ResponseDTO> response = normalizeHeaderController.getNormalizeDataTypeDropdown(type);
		assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
	}
	@Test
	public void testGetNormalizeLocalLocation() {
		ResponseDTO mockedResponse = new ResponseDTO(false, new HashMap<>(), null);
		when(normalizeHeaderService.getNormalizeLocalLocationDropdown()).thenReturn(mockedResponse);
		ResponseEntity<ResponseDTO> response = normalizeHeaderController.getNormalizeLocalLocation();
		assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testGetNormalizedData() {
		PipelineOverviewDTO pipelineOverviewDTO = new PipelineOverviewDTO();
		pipelineOverviewDTO.setNodeId("SampleNodeId");
		ResponseDTO mockedResponse = new ResponseDTO(true, new ArrayList<>(), null);
		when(normalizeHeaderService.getNormalizedData(pipelineOverviewDTO)).thenReturn(mockedResponse);
		ResponseEntity<ResponseDTO> response = normalizeHeaderController.getNormalizedData(pipelineOverviewDTO);
		assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
	}
	
	@Test
	public void testGetDataWarehousePreview() {
		DataWarehousePreviewDTO dataWarehousePreviewDTO = new DataWarehousePreviewDTO();
		dataWarehousePreviewDTO.setNodeId("SampleNodeId");
		ResponseDTO mockedResponse = new ResponseDTO(true, new HashMap<String, Object>(), null);
		when(normalizeHeaderService.getDataWarehousePreview(dataWarehousePreviewDTO)).thenReturn(mockedResponse);
		ResponseEntity<ResponseDTO> response = normalizeHeaderController.getDataWarehousePreview(dataWarehousePreviewDTO);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
		assertTrue(response.getBody().isSuccess());
	}


}
