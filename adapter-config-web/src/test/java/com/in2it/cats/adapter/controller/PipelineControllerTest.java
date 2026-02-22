package com.in2it.cats.adapter.controller;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.adapter.dto.ParsingLogicTypeDTO;
import com.in2it.cats.adapter.dto.PipelineByIdDTO;
import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.dto.PipelineFilterDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RestorePielineRequestDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.service.PipelineService;
//import com.in2it.cats.adapter.service.ScdfKafkaConsumerService;
import com.in2it.cats.adapter.v2.service.PipelineserviceV2;

@ExtendWith(MockitoExtension.class)
public class PipelineControllerTest {

    @InjectMocks
    private PipelineController pipelineController;
    @Mock
    PipelineService pipelineService;
    
    @Mock
    PipelineserviceV2 pipelineserviceV2;
    
//    @Autowired
//    private ScdfKafkaConsumerService scdfKafkaConsumerService;


    @Test
    public void testSavePipeline() {
        PipelineDTO pipelineDTO = new PipelineDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, "Pipeline saved successfully", null);
        when(pipelineService.savePipeline(pipelineDTO, false)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.savePipeline(pipelineDTO, false);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).savePipeline(pipelineDTO, false);
    }

    @Test
    public void testGetAllPipelineList() {
        PipelineFilterDTO pipelineFilterDTO = new PipelineFilterDTO();
        int pageNumber = 0;
        String pipelineName = "Test123";
        int pageSize = 10;
        Map<String, Object> finalPipelineData = new HashMap<>();
        finalPipelineData.put("key1", "value1");
        finalPipelineData.put("key2", "value2");
        ResponseDTO expectedResponse = new ResponseDTO(true, finalPipelineData, null);
        when(pipelineserviceV2.getPipelines(pipelineFilterDTO,pageNumber,pageSize,pipelineName)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getAllPipelineList(pipelineFilterDTO, pageNumber, pageSize, pipelineName);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineserviceV2, times(1)).getPipelines(pipelineFilterDTO, pageNumber, pageSize, pipelineName);


    }

    @Test
    public void testGetPipelineById() {
        String pipelineID = "12345";
        PipelineByIdDTO pipelineResponseDto = new PipelineByIdDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true,pipelineResponseDto , null);
        when(pipelineserviceV2.getPipelineById(pipelineID)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getPipelineById(pipelineID);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineserviceV2, times(1)).getPipelineById(pipelineID);
    }


    @Test
    public void testCheckUniquePipelineName() {
        String pipelineName = "12345";
        ResponseDTO expectedResponse = new ResponseDTO(true,true , null);
        when(pipelineService.isUniquePipelineName(pipelineName)).thenReturn(true);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.checkUniquePipelineName(pipelineName);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).isUniquePipelineName(pipelineName);
    }

    @Test
    public void testGetAllParsingLogicType() {
        List<ParsingLogicTypeDTO> allParsingLogicTypes = new ArrayList<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,allParsingLogicTypes , null);
        when(pipelineService.getAllParsingLogicType()).thenReturn(allParsingLogicTypes);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getAllParsingLogicType();
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).getAllParsingLogicType();
    }

//    @Test
//    public void testGetLogPreviewMessages() {
//        String pipeLineId = "123";
//        String nodeId = "NODE123";
//        String bucketId = "BUCKET123";
//        int page = 0;
//        int size = 10;
//        LinkedHashMap<String, Object> finalResponse = new LinkedHashMap<>();
//        ResponseDTO expectedResponse = new ResponseDTO(true, finalResponse, null);
//        when(pipelineService.getLogPreviewMessages(pipeLineId, nodeId, bucketId, page, size)).thenReturn(expectedResponse);
//        ResponseDTO responseEntity = pipelineController.getLogPreviewMessages(pipeLineId, nodeId, bucketId, page, size);
//        assertEquals(expectedResponse, responseEntity);
//        assertEquals(finalResponse, responseEntity.getData());
//        assertNull(responseEntity.getErrorInfo());
//        verify(pipelineService, times(1)).getLogPreviewMessages(pipeLineId, nodeId, bucketId, page, size);
//    }

    @Test
    public void testPausePipeline() {
        String pipelineId = "1234";
        HashMap<String, String> response = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true,response , null);
        when(pipelineService.stopPipeline(pipelineId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.pausePipeline(pipelineId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).stopPipeline(pipelineId);
    }

//    @Test
//    public void testGetParseAndUnparseLogs() {
//        String pipeLineId = "123";
//        String nodeId = "NODE123";
//        String type = "TYPE123";
//        String previousNodeId = null;
//        int page = 0;
//        int size = 10;
//        Map<String, Object> finalParsedUnparsedLogs = new HashMap<>();
//        ResponseDTO expectedResponse = new ResponseDTO(true, finalParsedUnparsedLogs, null);
//        when(pipelineService.getParseAndUnparseLogs(pipeLineId, nodeId, type, previousNodeId, page, size)).thenReturn(expectedResponse);
//        ResponseDTO responseEntity = pipelineController.getParseAndUnparseLogs(pipeLineId, nodeId, type, previousNodeId, page, size);
//        assertEquals(expectedResponse, responseEntity);
//        assertEquals(finalParsedUnparsedLogs, responseEntity.getData());
//        assertNull(responseEntity.getErrorInfo());
//        verify(pipelineService, times(1)).getParseAndUnparseLogs(pipeLineId, nodeId, type, previousNodeId, page, size);
//    }

    @Test
    public void testPublishPipeline() {
        String pipeLineId = "123";
        HashMap<String, Object> response = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true, response, null);
        when(pipelineService.publishPipeline(pipeLineId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.publishPipeline(pipeLineId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).publishPipeline(pipeLineId);
    }

    @Test
    public void testDeleteNode() {
        String pipeLineId = "123";
        String nodeId = "NODE123";
        HashMap<String, String> response = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true, response, null);
        when(pipelineService.deleteNode(pipeLineId, nodeId)).thenReturn(expectedResponse);
        ResponseDTO responseEntity = pipelineController.deleteNode(pipeLineId, nodeId);
        assertEquals(expectedResponse, responseEntity);
        assertEquals(response, responseEntity.getData());
        assertNull(responseEntity.getErrorInfo());
        verify(pipelineService, times(1)).deleteNode(pipeLineId, nodeId);
    }

    @Test
    public void testGetDataPipeline() throws ParseException {
        String indexName = "123";
        int page = 0;
        int size = 10;
        Map<String, Object> finalResponse = new HashMap<>();
        ResponseDTO expectedResponse = new ResponseDTO(true, finalResponse, null);
        when(pipelineserviceV2.getDataPipeline(indexName,page,size)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getDataPipeline(indexName,page,size);

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineserviceV2, times(1)).getDataPipeline(indexName,page,size);
    }

    @Test
    public void testStartPipeline() {
        String pipelineID = "123";

        String response = "success";
        ResponseDTO expectedResponse = new ResponseDTO(true, response, null);

        when(pipelineService.deployPipeline(pipelineID)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.startPipeline(pipelineID);

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).deployPipeline(pipelineID);
    }
    
    
//    ================================================================================================================
    
    @Test
    public void testGetPipelineInfo() {
        String pipelineId = "123";
        ResponseDTO expectedResponse = new ResponseDTO(true, "pipeline info", null);
        when(pipelineserviceV2.getPipelineInfo(pipelineId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getPipelineInfo(pipelineId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineserviceV2, times(1)).getPipelineInfo(pipelineId);
    }

    @Test
    public void testGetStandards() {
        ResponseDTO expectedResponse = new ResponseDTO(true, "standards", null);
        when(pipelineService.getStandards()).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getStandards();
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).getStandards();
    }

    @Test
    public void testGetStages() {
        ResponseDTO expectedResponse = new ResponseDTO(true, "stages", null);
        when(pipelineService.getStages()).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getStages();
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).getStages();
    }

    @Test
    public void testGetVersionDropdown() {
        String groupId = "test-group";
        ResponseDTO expectedResponse = new ResponseDTO(true, "versions", null);
        when(pipelineService.getVersionDropDown(groupId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getVesrionDropdown(groupId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).getVersionDropDown(groupId);
    }

    @Test
    public void testGetAllPipelineList1() {
        int pageNumber = 0;
        int pageSize = 10;
        String pipelineName = "test";
        ResponseDTO expectedResponse = new ResponseDTO(true, "pipelines", null);
        when(pipelineserviceV2.getCurrentPipelineList(pageNumber, pageSize, pipelineName)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getAllPipelineList(pageNumber, pageSize, pipelineName);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineserviceV2, times(1)).getCurrentPipelineList(pageNumber, pageSize, pipelineName);
    }

    @Test
    public void testGetDataSourceConfigOverview() {
        String pipelineId = "123";
        ResponseDTO expectedResponse = new ResponseDTO(true, "config overview", null);
        when(pipelineService.getDataSourceConfigOverview(pipelineId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getDataSourceConfigOverview(pipelineId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).getDataSourceConfigOverview(pipelineId);
    }

    @Test
    public void testGetDataParsingOverview() {
        PipelineOverviewDTO overviewDTO = new PipelineOverviewDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, "parsing overview", null);
        when(pipelineService.getDataParsingOverview(overviewDTO)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getDataParsingOverview(overviewDTO);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).getDataParsingOverview(overviewDTO);
    }

    @Test
    public void testGetDataClassificationOverview() {
        PipelineOverviewDTO overviewDTO = new PipelineOverviewDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, "classification overview", null);
        when(pipelineserviceV2.getDataClassificationOverview(overviewDTO)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getDataClassificationOverview(overviewDTO);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineserviceV2, times(1)).getDataClassificationOverview(overviewDTO);
    }

    @Test
    public void testGetWarehouseOverview() {
        String pipelineId = "123";
        ResponseDTO expectedResponse = new ResponseDTO(true, "warehouse overview", null);
        when(pipelineService.getWarehouseOverview(pipelineId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getWarehouseOverview(pipelineId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).getWarehouseOverview(pipelineId);
    }

    @Test
    public void testDeletePipelineNode() {
        String pipelineId = "123";
        String nodeId = "456";
        ResponseDTO expectedResponse = new ResponseDTO(true, "node deleted", null);
        when(pipelineService.deletePipelineNode(pipelineId, nodeId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.deletePipelineNode(pipelineId, nodeId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).deletePipelineNode(pipelineId, nodeId);
    }

    @Test
    public void testRestorePipeline() {
        RestorePielineRequestDTO requestDTO = new RestorePielineRequestDTO();
        requestDTO.setSourcePipelineId("source123");
        requestDTO.setTargetPipelineId("target123");
        ResponseDTO expectedResponse = new ResponseDTO(true, "pipeline restored", null);
        when(pipelineserviceV2.restorePipeline(requestDTO.getSourcePipelineId(), requestDTO.getTargetPipelineId())).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.restorePipeline(requestDTO);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineserviceV2, times(1)).restorePipeline(requestDTO.getSourcePipelineId(), requestDTO.getTargetPipelineId());
    }

    @Test
    public void testRestorePipelineWithSameIdsShouldThrowException() {
        RestorePielineRequestDTO requestDTO = new RestorePielineRequestDTO();
        requestDTO.setSourcePipelineId("sameId");
        requestDTO.setTargetPipelineId("sameId");
        assertThrows(CatsCustomException.class, () -> pipelineController.restorePipeline(requestDTO));
    }

    @Test
    public void testPauseCustomPipeline() {
        String pipelineId = "123";
        ResponseDTO expectedResponse = new ResponseDTO(true, "pipeline paused", null);
        when(pipelineService.stopCustomPipeline(pipelineId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.pauseCustomPipeline(pipelineId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).stopCustomPipeline(pipelineId);
    }

    @Test
    public void testGetPipelineWithConnectionId() {
        String connectionId = "conn123";
        int page = 0;
        int size = 10;
        ResponseDTO expectedResponse = new ResponseDTO(true, "pipelines with connection", null);
        when(pipelineserviceV2.getPipelineWithConnectionId(connectionId, page, size)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getPipelineWithConnectionId(connectionId, page, size);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineserviceV2, times(1)).getPipelineWithConnectionId(connectionId, page, size);
    }

    @Test
    public void testGetPipelineWithConnectionIdList() {
        String connectionId = "conn123";
        ResponseDTO expectedResponse = new ResponseDTO(true, "pipelines with connection list", null);
        when(pipelineserviceV2.getPipelineWithConnectionIdList(connectionId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.getPipelineWithConnectionIdList(connectionId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineserviceV2, times(1)).getPipelineWithConnectionIdList(connectionId);
    }

    @Test
    public void testMarkIsAffectedFalse() {
        String pipelineId = "123";
        ResponseDTO expectedResponse = new ResponseDTO(true, "marked unaffected", null);
        when(pipelineService.markIsAffectedFalse(pipelineId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.markIsAffectedFalse(pipelineId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineService, times(1)).markIsAffectedFalse(pipelineId);
    }


    @Test
    public void testIsLivePipelineExistWithConnectionId() {
        String connectionId = "conn123";
        ResponseDTO expectedResponse = new ResponseDTO(true, true, null);
        when(pipelineserviceV2.isLivePipelineExistWithConnectionId(connectionId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = pipelineController.isLivePipelineExistWithConnectionId(connectionId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(pipelineserviceV2, times(1)).isLivePipelineExistWithConnectionId(connectionId);
    }

}