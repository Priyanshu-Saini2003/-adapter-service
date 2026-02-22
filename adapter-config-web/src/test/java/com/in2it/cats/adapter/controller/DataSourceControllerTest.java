package com.in2it.cats.adapter.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.DataSourceDTO;
import com.in2it.cats.adapter.dto.GrokDTO;
import com.in2it.cats.adapter.dto.IndexDataRequestDTO;
import com.in2it.cats.adapter.dto.IndexHeaderDTO;
import com.in2it.cats.adapter.dto.ParseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.master.entity.DataNormalisationDatatypeMaster;
import com.in2it.cats.adapter.master.entity.GrokEntity;
import com.in2it.cats.adapter.service.BucketDetailsService;
import com.in2it.cats.adapter.service.DataSourceService;
import com.in2it.cats.adapter.util.ElasticIndexUtil;

import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
public class DataSourceControllerTest {

    @InjectMocks
    DataSourceController dataSourceController;
    @Mock
    DataSourceService dataSourceService;
    @Mock
    BucketDetailsService bucketDetailsService;

    @Test
    public void testGetAllProcessorOperators() {
        int pageNumber=0;
        int pageSize=10;
        String name = "OPERATOR_NAME";
        Map<String, Object> finalProcessorOperatorData = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,finalProcessorOperatorData,null);
        when(dataSourceService.getAllProcessorOperators(pageNumber,pageSize,name)).thenReturn(finalProcessorOperatorData);
        ResponseEntity<ResponseDTO> finalResponse = dataSourceController.getAllProcessorOperators(pageNumber,pageSize,name);
        assertEquals(HttpStatus.OK, finalResponse.getStatusCode());
        assertEquals(expectedResponse, finalResponse.getBody());
        verify(dataSourceService, times(1)).getAllProcessorOperators(pageNumber, pageSize, name);
    }

    @Test
    public void testGetAllIndexHeaders() throws IOException {
        String indexId = "INDEX_ID_123";
        IndexHeaderDTO allIndexHeaders = new IndexHeaderDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, allIndexHeaders, null);
        when(dataSourceService.getAllIndexHeaders(indexId)).thenReturn(allIndexHeaders);
        ResponseEntity<ResponseDTO> finalResponse = dataSourceController.getAllIndexHeaders(indexId);
        assertEquals(HttpStatus.OK, finalResponse.getStatusCode());
        assertEquals(expectedResponse, finalResponse.getBody());
        verify(dataSourceService, times(1)).getAllIndexHeaders(indexId);
    }

    @Test
    public void testGetAllDataNormalisationDataType() {
        List<DataNormalisationDatatypeMaster> allDataNormalisationData = new ArrayList<>();
        ResponseDTO expectedResponse = new ResponseDTO(true, allDataNormalisationData, null);
        when(dataSourceService.getAllDataNormalisationDataType()).thenReturn(allDataNormalisationData);
        ResponseEntity<ResponseDTO> finalResponse = dataSourceController.getAllDataNormalisationDataType();
        assertEquals(HttpStatus.OK, finalResponse.getStatusCode());
        assertEquals(expectedResponse, finalResponse.getBody());
        verify(dataSourceService, times(1)).getAllDataNormalisationDataType();
    }

    @Test
    public void testGetWarehouseData() {
        int pageNumber = 0;
        int pageSize = 10;
        Map<String,Object> warehouseData = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true, warehouseData, null);
        when(dataSourceService.getWarehouseData(pageNumber,pageSize,"searchKey")).thenReturn(warehouseData);
        ResponseEntity<ResponseDTO> finalResponse = dataSourceController.getWarehouseData(pageNumber,pageSize,"searchKey");
        assertEquals(HttpStatus.OK, finalResponse.getStatusCode());
        assertEquals(expectedResponse, finalResponse.getBody());
        verify(dataSourceService, times(1)).getWarehouseData(pageNumber, pageSize,"searchKey");
    }

    @Test
    public void testGetDestinationOperators() {
        String operatorName = "OP";
        int page = 0;
        int size = 10;
        Map<String, Object> response = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,response , null);
        when(dataSourceService.getDestinationOperators(operatorName, page, size)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = dataSourceController.getDestinationOperators(operatorName, page, size);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataSourceService, times(1)).getDestinationOperators(operatorName, page, size);
    }

    @Test
    public void testSourceDropdown() {
        String searchConnectionName = "ABCD";
        List<DataSourceDTO> dataSourceDTOS = new ArrayList<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,dataSourceDTOS , null);
        when(dataSourceService.getSourceDropDown(searchConnectionName)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = dataSourceController.sourceDropdown(searchConnectionName);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataSourceService, times(1)).getSourceDropDown(searchConnectionName);
    }

    @Test
    public void testSourceOperaor() {
        String sourceName = "ABCD";
        String sourceCategoryId = "1234";
        int pageNumber = 0;
        int pageSize = 10;
        Map<String, Object> sourceResponse = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,sourceResponse , null);
        when(dataSourceService.getAllSourceOperator(pageNumber,pageSize,sourceName,sourceCategoryId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = dataSourceController.sourceOperaor(pageNumber,pageSize,sourceName,sourceCategoryId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataSourceService, times(1)).getAllSourceOperator(pageNumber,pageSize,sourceName,sourceCategoryId);
    }

    @Test
    public void testGetIndices() {
        String connectionId = "1234";
        int pageNumber = 0;
        int pageSize = 10;
        Map<String,Object> paginatedData=new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,paginatedData , null);
        when(dataSourceService.getIndices(connectionId, pageNumber,pageSize)).thenReturn(expectedResponse);
        ResponseEntity<?> responseEntity = dataSourceController.getIndices(connectionId, pageNumber,pageSize);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataSourceService, times(1)).getIndices(connectionId, pageNumber,pageSize);
    }

    @Test
    public void testGetGroks() {
        String parseId = "1234";
        List<GrokEntity> grokList = new ArrayList<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,grokList , null);
        when(dataSourceService.getGroks(parseId)).thenReturn(expectedResponse);
        ResponseEntity<?> responseEntity = dataSourceController.getGroks(parseId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataSourceService, times(1)).getGroks(parseId);
    }

    //@Test
    public void testGetIndexDataWithTimestamp() {
        IndexDataRequestDTO indexDataRequestDTO = new IndexDataRequestDTO();
        HashMap<String, Object> result = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,result , null);
        when(dataSourceService.getIndexDataWithTimestamp(indexDataRequestDTO)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = dataSourceController.getIndexDataWithTimestamp(indexDataRequestDTO);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataSourceService, times(1)).getIndexDataWithTimestamp(indexDataRequestDTO);
    }

    @Test
    public void testGetMessagesOfNewHeaders() throws IOException {

        String pipelineId = "1234";
        String nodeId = "NODE123";
        String previousNodeId = null;
        int pageNumber = 0;
        int pageSize = 10;
        Map<String, Object> finalData = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,finalData , null);
        when(dataSourceService.getMessagesOfNewHeaders(pipelineId,nodeId,previousNodeId,pageNumber,pageSize)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = dataSourceController.getMessagesOfNewHeaders(pipelineId,nodeId,previousNodeId,pageNumber,pageSize);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataSourceService, times(1)).getMessagesOfNewHeaders(pipelineId,nodeId,previousNodeId,pageNumber,pageSize);
    }

    @Test
    public void testGetKeywordSuggestion() {
        String indexName = "1234";
        String headerName = "HEAD1234";
        String searchName = null;
        Object[] resultsArray = new Object[5];
        ResponseDTO expectedResponse = new ResponseDTO(true,resultsArray , null);
        when(dataSourceService.getKeywordSuggestion(indexName,headerName,searchName)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = dataSourceController.getKeywordSuggestion(indexName,headerName,searchName);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataSourceService, times(1)).getKeywordSuggestion(indexName,headerName,searchName);
    }

    @Test
    public void testSourceOperaorCategory() {
        int pageNumber = 0 ;
        int pageSize = 10;
        Map<String, Object> sourceCategoryResponse = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true, sourceCategoryResponse, null);
        when(dataSourceService.getAllSourceCategory(pageNumber, pageSize)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = dataSourceController.sourceOperaorCategory(pageNumber, pageSize);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataSourceService, times(1)).getAllSourceCategory(pageNumber, pageSize);
    }

    @Test
    public void testDownloadSampleFile() throws IOException {
        HttpServletResponse response = mock(HttpServletResponse.class);
        dataSourceController.downloadSampleFile(response);
        verify(dataSourceService, times(1)).downloadSampleFile(response);
    }

    @Test
    public void testSaveGrok() {
        GrokDTO grokDTO = new GrokDTO();
        Map<String,String> response=new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,response , null);
        when(dataSourceService.save(grokDTO)).thenReturn(expectedResponse);
        ResponseEntity<?> responseEntity = dataSourceController.saveGrok(grokDTO);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(dataSourceService, times(1)).save(grokDTO);
    }
    
    @Test
    public void testParseLog() {
    	ParseDTO parseDTO = new ParseDTO();
        Map<String,Object> response=new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,response , null);
        when(bucketDetailsService.parseLog(parseDTO)).thenReturn(expectedResponse);
        ResponseEntity<?> responseEntity = dataSourceController.parseLog(parseDTO);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
    }
    
    @Test
    public void testGetBucketHeaders() {
    	ResponseEntity<?> responseEntity = dataSourceController.getBucketHeaders("SampleNodeId", "SamplePreviousNodeId", "SampleBucketId");
    	assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }
    
    @Test
    public void testGetParsedUnparsedHeaders() {
    	ResponseEntity<?> responseEntity = dataSourceController.getParsedUnparsedHeaders("SampleNodeId", "SamplePreviousNodeId", "SampleParse");
    	assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }
    
    @Test
    public void testGetListOfHeaders() {
    	ResponseDTO expectedResponse = new ResponseDTO(true, "This api has been updated" , null);
    	ResponseEntity<ResponseDTO> responseEntity = dataSourceController.getListOfHeaders("SamplePreviousNodeId", 0, 10);
    	assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
    }
    
    @Test
    public void testGetDataPreviewMessages() {
    	ResponseDTO expectedResponse = new ResponseDTO(true, "This api has been updated" , null);
    	ResponseEntity<ResponseDTO> responseEntity = dataSourceController.getDataPreviewMessages("SampleCurrentNodeId", "SamplePreviousNodeId", "SampleBucketId", 0, 10);
    	assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    	assertEquals(expectedResponse, responseEntity.getBody());
    }
    
    @Test
    public void testDeleteCustomIndex() {
    	String customIndexName = "test-index";
    	ResponseDTO expectedResponse = new ResponseDTO(true, "Index deleted", null);

        try (MockedStatic<ElasticIndexUtil> mockedStatic =
                     Mockito.mockStatic(ElasticIndexUtil.class)) {

            mockedStatic
                    .when(() -> ElasticIndexUtil.deleteCustomIndex(customIndexName))
                    .thenReturn(expectedResponse);

            ResponseEntity<?> response = dataSourceController.deleteCustomIndex(customIndexName);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(expectedResponse, response.getBody());
        }
    }
    
    @Test
    public void testGetCustomIndexDataWithTimestamp() throws IOException {
    	CustomIndexDataRequestDTO customIndexDataRequestDTO = new CustomIndexDataRequestDTO();
    	customIndexDataRequestDTO.setIndexName("SampleIndexName");
    	
    	ResponseDTO expectedResponse = new ResponseDTO(true, "This api has been updated" , null);
    	ResponseEntity<ResponseDTO> responseEntity = dataSourceController.getCustomIndexDataWithTimestamp(customIndexDataRequestDTO);
    	assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    	assertEquals(expectedResponse, responseEntity.getBody());
    }
    
    @Test
    public void testGetLogsOfIndex() {
    	String indexName = "SampleIndexName";
        Map<String,Object> response=new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,response , null);
        when(dataSourceService.getLogsOfIndex(indexName, 0, 10)).thenReturn(expectedResponse);
        ResponseEntity<?> responseEntity = dataSourceController.getLogsOfIndex(indexName, 0, 10);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
    }
    
    @Test
    public void testGetDataBasedOnConnectionNameWithTimestamp() {
    	String connectionName = "SampleConnectionName";
        Map<String,Object> response=new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,response , null);
        when(dataSourceService.getIndexDataWithTimestampUsingConectionName(connectionName, 0, 10)).thenReturn(expectedResponse);
        ResponseEntity<?> responseEntity = dataSourceController.getDataBasedOnConnectionNameWithTimestamp(connectionName, 0, 10);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
    }
    
}