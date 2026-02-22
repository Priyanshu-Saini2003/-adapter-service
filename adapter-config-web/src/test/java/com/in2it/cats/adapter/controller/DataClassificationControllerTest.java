package com.in2it.cats.adapter.controller;

import com.in2it.cats.adapter.dto.*;
import com.in2it.cats.adapter.master.entity.ClassificationCondition;
import com.in2it.cats.adapter.service.DataClassificationService;
import com.in2it.cats.adapter.service.DataSourceService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DataClassificationControllerTest {

    @InjectMocks
    private DataClassificationController dataClassificationController;
    @Mock
    DataClassificationService dataClassificationService;

    @Test
    public void testGetAllClassificationCondition(){
        List<ClassificationCondition> allCondition = new ArrayList<>();
        ResponseDTO expectedResponse = new ResponseDTO(true, allCondition,null);
        when(dataClassificationService.getAllClassificationCondition()).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = dataClassificationController.getAllClassificationCondition();
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataClassificationService, times(1)).getAllClassificationCondition();
    }
    
    @Test
    void testMetricTypeDropdown() {
        ResponseDTO expectedResponse = new ResponseDTO(true, new HashMap<>(), null);
        when(dataClassificationService.metricCategoryAndTypeDropDown()).thenReturn(expectedResponse);

        ResponseEntity<ResponseDTO> responseEntity = dataClassificationController.metricTypeDropdown();

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataClassificationService, times(1)).metricCategoryAndTypeDropDown();
    }
    
    @Test
    void testGroupByDropDown() {
        ResponseDTO expectedResponse = new ResponseDTO(true, new HashMap<>(), null);
        when(dataClassificationService.groupByDropDown()).thenReturn(expectedResponse);

        ResponseEntity<ResponseDTO> responseEntity = dataClassificationController.groupByDropDown();

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataClassificationService, times(1)).groupByDropDown();
    }
    
    @Test
    void testSaveDataClassificationData() {
        ResponseEntity<ResponseDTO> response = dataClassificationController.saveDataClassificationData(new DataClassificationDTO());
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
        assertEquals("This api has been updated", response.getBody().getData());
    }
    
    @Test
    void testGetClassificationBucketData() throws Exception {
        String nodeId = "node123";
        String previousNodeId = "prev456";
        int page = 1;
        int size = 10;
        Map<String, Object> mockData = Map.of("key", "value");
        when(dataClassificationService.getClassificationBucketData(nodeId, previousNodeId, page, size)).thenReturn(mockData);
        ResponseEntity<ResponseDTO> response = dataClassificationController.getClassificationBucketData(nodeId, previousNodeId, page, size);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
        assertEquals(mockData, response.getBody().getData());
        verify(dataClassificationService, times(1)).getClassificationBucketData(nodeId, previousNodeId, page, size);
    }
    
    @Test
    void testGetPreviewMessages() throws Exception {
        LogDataPreviewDTO previewDTO = new LogDataPreviewDTO();
        previewDTO.setNodeId("123");
        previewDTO.setSize(10);
        ResponseDTO mockedResponse = new ResponseDTO(true, new HashMap<>(), null);
        when(dataClassificationService.getPreviewMessages(any(LogDataPreviewDTO.class))).thenReturn(mockedResponse);
        ResponseEntity<ResponseDTO> response = dataClassificationController.getPreviewMessages(previewDTO);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
    }
    
    @Test
    void testGetPausedAndUnparsedLog() {
    	ParseUnparseRequestDTO parseUnparseRequestDTO = new ParseUnparseRequestDTO();
    	parseUnparseRequestDTO.setNodeId("SampleNodeId");
    	parseUnparseRequestDTO.setPage(5);
    	
    	ResponseDTO mockedResponse = new ResponseDTO(true, new HashMap<>(), null);
    	when(dataClassificationService.getPasedAndUnparsedLog(parseUnparseRequestDTO)).thenReturn(mockedResponse);
    	ResponseEntity<ResponseDTO> response = dataClassificationController.getPausedAndUnparsedLog(parseUnparseRequestDTO);
    	assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
    }

}
