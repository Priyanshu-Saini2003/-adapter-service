package com.in2it.cats.adapter.controller;

import com.in2it.cats.adapter.dto.ElasticDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.service.ElasticSearchIndexService;

import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.mockito.Mockito.*;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;


@ExtendWith(MockitoExtension.class)
public class ElasticSearchQueryControllerTest {

    @InjectMocks
    ElasticSearchQueryController elasticSearchQueryController;
    @Mock
    ElasticSearchIndexService elasticSearchIndexService;

    @Test
    public void testGetLogIdInfo_Success() {
        String logId = "1234";
        Map<String, List<Map<String, Object>>> response = new HashMap<>();
        when(elasticSearchIndexService.getLogIdInfo(logId)).thenReturn(response);
        ResponseDTO expectedResponse = new ResponseDTO(true, response, null);
        ResponseEntity<ResponseDTO> responseEntity = elasticSearchQueryController.getLogIdInfo(logId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(elasticSearchIndexService, times(1)).getLogIdInfo(logId);
    }

    @Test
    public void testSearch_Success() {
        ElasticDTO elasticDTO = new ElasticDTO();
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("key", "value");
        ResponseDTO expectedResponse = new ResponseDTO(true, mockResponse, null);
        when(elasticSearchIndexService.search(elasticDTO)).thenReturn(mockResponse);
        ResponseEntity<ResponseDTO> responseEntity = elasticSearchQueryController.search(elasticDTO);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(elasticSearchIndexService, times(1)).search(elasticDTO);
    }

    @Test
    void testStringToQueryConvertorSuccess() {

        String query = "categorisation = 'DistributedTraces'";
        SearchSourceBuilder mockSearchSource = new SearchSourceBuilder();
        when(elasticSearchIndexService.stringToQueryConvertor(query)).thenReturn(mockSearchSource);

        ResponseEntity<ResponseDTO> response = elasticSearchQueryController.stringToQueryConvertor(query);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
        assertNull(response.getBody().getData());
    }




}