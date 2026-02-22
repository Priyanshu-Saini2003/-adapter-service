//package com.in2it.cats.adapter.controller;
//
//import com.in2it.cats.adapter.dto.*;
//import com.in2it.cats.adapter.service.ElasticSearchIndexService;
//import com.in2it.cats.adapter.service.WorkStationService;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.io.IOException;
//import java.util.*;
//
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import static org.mockito.Mockito.*;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertNull;
//
//
//@ExtendWith(MockitoExtension.class)
//public class WorkStationControllerTest {
//
//    @InjectMocks
//    WorkStationController workStationController;
//    @Mock
//    WorkStationService workStationService;
//
//    @Test
//    public void testSaveSearchQuery() {
//        WorkStationSearchQueryDTO searchQuery = new WorkStationSearchQueryDTO();
//        HashMap<String, Object> response = new HashMap<>();
//        ResponseDTO expectedResponse = new ResponseDTO(true, response, null);
//        when(workStationService.saveSearchQuery(searchQuery)).thenReturn(expectedResponse);
//        ResponseEntity<ResponseDTO> responseEntity = workStationController.saveSearchQuery(searchQuery);
//        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
//        assertEquals(expectedResponse, responseEntity.getBody());
//        verify(workStationService, times(1)).saveSearchQuery(searchQuery);
//    }
//
//    @Test
//    public void testGetDataForGraphRepresentation() throws IOException {
//        GraphsSpecificDTO graphsSpecificDTO = new GraphsSpecificDTO();
//        Integer interval = 30;
//        List<GraphDetailsDTO> mockGraphDetails = new ArrayList<>();
//        GraphDetailsDTO graphDetails = new GraphDetailsDTO();
//        ResponseDTO expectedResponse = new ResponseDTO(true, mockGraphDetails, null);
//        when(workStationService.getDataBySourceIdForGraphicalRepresentation(graphsSpecificDTO, interval))
//                .thenReturn(mockGraphDetails);
//        ResponseEntity<ResponseDTO> responseEntity = workStationController.getDataForGraphRepresentation(graphsSpecificDTO, interval);
//        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
//        assertEquals(expectedResponse, responseEntity.getBody());
//        verify(workStationService, times(1)).getDataBySourceIdForGraphicalRepresentation(graphsSpecificDTO, interval);
//    }
//
//    @Test
//    public void testGetIndexNameDeopDownOfDataWarehouse() {
//        List<String> dataWarehouseId = Arrays.asList("1", "2", "3");
//        ResponseDTO expectedResponse = new ResponseDTO(true, new ArrayList<>(), null);
//        when(workStationService.getDataLakeIndex(dataWarehouseId)).thenReturn(expectedResponse);
//        ResponseEntity<ResponseDTO> responseEntity = workStationController.getIndexNameDeopDownOfDataWarehouse(dataWarehouseId);
//        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
//        assertEquals(expectedResponse, responseEntity.getBody());
//        verify(workStationService, times(1)).getDataLakeIndex(dataWarehouseId);
//    }
//
//    @Test
//    public void testGetDataByIndexNameAndLogId() {
//        String indexName = "index1";
//        String logid = "log123";
//        ResponseDTO expectedResponse = new ResponseDTO(true, new ArrayList<>(), null);
//        when(workStationService.getDataByIndexNameAndLogId(indexName, logid)).thenReturn(expectedResponse);
//        ResponseEntity<ResponseDTO> responseEntity = workStationController.getDataByIndexNameAndLogId(indexName, logid);
//        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
//        assertEquals(expectedResponse, responseEntity.getBody());
//        verify(workStationService, times(1)).getDataByIndexNameAndLogId(indexName, logid);
//    }
//
//    @Test
//    public void testGetDataLakeIndexDropDown() {
//        List<String> dataWarehouseId = Arrays.asList("dw1", "dw2");
//        List<LinkedHashMap<String, List<String>>> mockDataLakeIndexDropDown = new ArrayList<>();
//        LinkedHashMap<String, List<String>> mockIndex = new LinkedHashMap<>();
//        mockIndex.put("indexName", Arrays.asList("index1", "index2", "index3"));
//        mockDataLakeIndexDropDown.add(mockIndex);
//        when(workStationService.getDataLakeIndexDropDown(dataWarehouseId)).thenReturn(mockDataLakeIndexDropDown);
//        ResponseEntity<?> responseEntity = workStationController.getDataLakeIndexDropDown(dataWarehouseId);
//        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
//        assertEquals(mockDataLakeIndexDropDown, responseEntity.getBody());
//        verify(workStationService, times(1)).getDataLakeIndexDropDown(dataWarehouseId);
//    }
//
//
//
//    @Test
//    public void testGetAllWorkStation() {
//        int pageNumber = 0;
//        int pageSize = 5;
//        Map<String, Object> workStationMap = new HashMap<>();
//        ResponseDTO expectedResponse = new ResponseDTO(true, workStationMap, null);
//        when(workStationService.getAllWorkStation(pageNumber, pageSize)).thenReturn(workStationMap);
//        ResponseEntity<ResponseDTO> responseEntity = workStationController.getAllWorkStation(pageNumber, pageSize);
//        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
//        assertEquals(expectedResponse, responseEntity.getBody());
//        verify(workStationService, times(1)).getAllWorkStation(pageNumber, pageSize);
//    }
//
//    @Test
//    public void testDeleteWorkStation() {
//        String workStationID = "12345";
//        String responseMessage = "WorkStation deleted successfully";
//        ResponseDTO expectedResponse = new ResponseDTO(true, responseMessage, null);
//        when(workStationService.deleteWorkStation(workStationID)).thenReturn(responseMessage);
//        ResponseEntity<ResponseDTO> responseEntity = workStationController.deleteWorkStation(workStationID);
//        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
//        assertEquals(expectedResponse, responseEntity.getBody());
//        verify(workStationService, times(1)).deleteWorkStation(workStationID);
//    }
//
//
//
//}
