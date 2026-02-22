package com.in2it.cats.adapter.v2.controller;

import static org.hamcrest.CoreMatchers.any;
import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.DataAndHeaderSuggestionDTO;
import com.in2it.cats.adapter.dto.FirstLayerParsingDataRequestDTO;
import com.in2it.cats.adapter.dto.ParseUnparseRequestDTO;
import com.in2it.cats.adapter.dto.ParsingDataPreviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SaveQueryDTO;
import com.in2it.cats.adapter.v2.dto.BucketCreationDTO;
import com.in2it.cats.adapter.v2.dto.LogicDTO;
import com.in2it.cats.adapter.v2.dto.ParsingDTO;
import com.in2it.cats.adapter.v2.dto.RemoveLogicDTO;
import com.in2it.cats.adapter.v2.dto.SecondLayerParseDTO;
import com.in2it.cats.adapter.v2.service.DataParsingService;

@ExtendWith(MockitoExtension.class)
public class DataParsingControllerTest {

    @Mock
    private DataParsingService parsingLogicService;

    @InjectMocks
    private DataParsingController dataParsingController;


    @Test
    public void testGetAllQuery() {
        ResponseDTO expectedResponse = new ResponseDTO(true, "All queries", null);
        when(parsingLogicService.getAllParsingQuery()).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> response = dataParsingController.getAllQuery();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).getAllParsingQuery();
    }

    @Test
    public void testIsNameUnique() {
        String queryName = "testQuery";
        when(parsingLogicService.isQueryNameUnique(queryName)).thenReturn(true);
        ResponseEntity<Boolean> response = dataParsingController.isNameUnique(queryName);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
        verify(parsingLogicService, times(1)).isQueryNameUnique(queryName);
    }

    @Test
    public void testGetAppliedQuerySuggestions() {
        String queryPattern = "test";
        ResponseDTO expectedResponse = new ResponseDTO(true, "Suggestions", null);
        when(parsingLogicService.getAppliedQuerySuggestions(queryPattern)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> response = dataParsingController.getAppliedQuerySuggestions(queryPattern);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).getAppliedQuerySuggestions(queryPattern);
    }

    @Test
    public void testIsGrokNameUnique() {
        String grokName = "testGrok";
        when(parsingLogicService.isGrokNameUnique(grokName)).thenReturn(true);
        ResponseEntity<Boolean> response = dataParsingController.isGrokNameUnique(grokName);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
        verify(parsingLogicService, times(1)).isGrokNameUnique(grokName);
    }

    @Test
    public void testGetGrokPatternSuggestions() {
        String grokPattern = "%{WORD}";
        ResponseDTO expectedResponse = new ResponseDTO(true, "Grok suggestions", null);
        when(parsingLogicService.getGrokPatternSuggestions(grokPattern)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> response = dataParsingController.getGrokPatternSuggestions(grokPattern);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).getGrokPatternSuggestions(grokPattern);
    }


    @Test
    public void testCheckUniqueLogicName() {
        String logicName = "testLogic";
        String nodeId = "node1";
        String pipelineId = "pipeline1";
        when(parsingLogicService.checkUniqueLogicName(logicName, nodeId, pipelineId)).thenReturn(new ResponseDTO(true, true, null));
        ResponseEntity<?> response = dataParsingController.checkUniqueLogicName(logicName, nodeId, pipelineId);
        assertEquals(HttpStatus.OK, response.getStatusCode());

    }



    @Test
    public void testGetCustomIndexDataWithTimestamp() {
        CustomIndexDataRequestDTO dto = new CustomIndexDataRequestDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, "Index data", null);
        when(parsingLogicService.getCustomIndexDataWithTimestamp(dto)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> response = dataParsingController.getCustomIndexDataWithTimestamp(dto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).getCustomIndexDataWithTimestamp(dto);
    }

    @Test
    public void testGetFirstLevelParsingData() {
        FirstLayerParsingDataRequestDTO dto = new FirstLayerParsingDataRequestDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, "First layer data", null);
        when(parsingLogicService.getFirstLayerParsingData(dto)).thenReturn(expectedResponse);
        ResponseEntity<?> response = dataParsingController.getFirstLevelParsingData(dto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).getFirstLayerParsingData(dto);
    }

    @Test
    public void testHeaderInfo() {
        String nodeId = "node1";
        ResponseDTO expectedResponse = new ResponseDTO(true, "Header info", null);
        when(parsingLogicService.getHeaderInfo(nodeId)).thenReturn(expectedResponse);
        ResponseEntity<?> response = dataParsingController.headerInfo(nodeId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).getHeaderInfo(nodeId);
    }

    @Test
    public void testGetPreviewMessages() {
        ParsingDataPreviewDTO dto = new ParsingDataPreviewDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, "Preview messages", null);
        when(parsingLogicService.getPreviewMessages(dto)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> response = dataParsingController.getPreviewMessages(dto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).getPreviewMessages(dto);
    }

    @Test
    public void testHeaderAndDataSuggestion() throws IOException {
        DataAndHeaderSuggestionDTO dto = new DataAndHeaderSuggestionDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, "Suggestions", null);
        when(parsingLogicService.HeaderSuggestionAndDataSuggestion(dto)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> response = dataParsingController.headerAndDataSuggestion(dto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).HeaderSuggestionAndDataSuggestion(dto);
    }

    @Test
    public void testGetPausedAndUnparsedLog() {
        ParseUnparseRequestDTO dto = new ParseUnparseRequestDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, "Parsed and unparsed logs", null);
        when(parsingLogicService.getPasedAndUnparsedLog(dto)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> response = dataParsingController.getPausedAndUnparsedLog(dto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).getPasedAndUnparsedLog(dto);
    }

    @Test
    public void testGetTotalParseUnparseCount() {
        String nodeId = "node1";
        ResponseDTO expectedResponse = new ResponseDTO(true, "Counts", null);
        when(parsingLogicService.getTotalParseUnparseCount(nodeId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> response = dataParsingController.getTotalParseUnparseCount(nodeId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).getTotalParseUnparseCount(nodeId);
    }

    @Test
    public void testGetPreviewMessagesCount() {
        ParsingDataPreviewDTO dto = new ParsingDataPreviewDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, "Preview count", null);
        when(parsingLogicService.getPreviewMessagesCount(dto)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> response = dataParsingController.getPreviewMessagesCount(dto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService, times(1)).getPreviewMessagesCount(dto);
    }
    
    @Test
    public void testSaveQuery_Success() {
        SaveQueryDTO dto = new SaveQueryDTO("1", "testQuery", "SELECT * FROM test");
        ResponseDTO expectedResponse = new ResponseDTO(true, "Query saved successfully", null);
        
        when(parsingLogicService.saveOrUpdateParsingQuery(dto)).thenReturn(expectedResponse);
        
        ResponseEntity<ResponseDTO> response = dataParsingController.saveQuery(dto);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService).saveOrUpdateParsingQuery(dto);
    }


    @Test
    public void testCreateBucket_Success() {
        BucketCreationDTO.BucketInfo bucketInfo = new BucketCreationDTO.BucketInfo(
            "parserValue",
            List.of(new BucketCreationDTO.Header(List.of("bucket1", "bucket2"), "header1"))
        );
        BucketCreationDTO dto = new BucketCreationDTO("node1", bucketInfo);
        ResponseDTO expectedResponse = new ResponseDTO(true, "Bucket created", null);
        
        when(parsingLogicService.createBucket(dto)).thenReturn(expectedResponse);
        
        ResponseEntity<?> response = dataParsingController.createBucket(dto);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService).createBucket(dto);
    }


    @Test
    public void testSaveLogic_Success() {
        LogicDTO.LogicBucketDTO bucket = new LogicDTO.LogicBucketDTO("bucket1", "module1");
        LogicDTO.HeaderDTO header = new LogicDTO.HeaderDTO("1", "header1");
        LogicDTO.LogicTypeDTO logicType = new LogicDTO.LogicTypeDTO("1", "type1");
        
        LogicDTO dto = new LogicDTO(
            "node1", "pipeline1", List.of(bucket), header, logicType, "logic1", "parsingLogic"
        );
        
        ResponseDTO expectedResponse = new ResponseDTO(true, "Logic saved", null);
        when(parsingLogicService.saveLogic(dto)).thenReturn(expectedResponse);
        
        ResponseEntity<?> response = dataParsingController.saveLogic(dto);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService).saveLogic(dto);
    }

    @Test
    public void testSecondLayerParsing_Success() {
        SecondLayerParseDTO.BucketHeaderInfo bucketHeader = 
            new SecondLayerParseDTO.BucketHeaderInfo("header1", List.of("bucket1"));
        
        SecondLayerParseDTO dto = new SecondLayerParseDTO(
            "node1", "pipeline1", List.of(bucketHeader), "parserValue", 
            "logicHeader", "parsingLogic", "logicType"
        );
        
        ResponseDTO expectedResponse = new ResponseDTO(true, "Second layer parsed", null);
        when(parsingLogicService.secondLayerParse(dto)).thenReturn(expectedResponse);
        
        ResponseEntity<?> response = dataParsingController.secondLayerParsing(dto);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService).secondLayerParse(dto);
    }


    @Test
    public void testSaveParsingNode_Success() {
        ParsingDTO.ParserDTO parser = new ParsingDTO.ParserDTO("1", "parser1");
        ParsingDTO.LogicInfoDTO.LogicBucketDTO logicBucket = 
            new ParsingDTO.LogicInfoDTO.LogicBucketDTO("bucket1", "module1");
        ParsingDTO.LogicInfoDTO.HeaderDTO header = 
            new ParsingDTO.LogicInfoDTO.HeaderDTO("1", "header1");
        ParsingDTO.LogicInfoDTO.LogicTypeDTO logicType = 
            new ParsingDTO.LogicInfoDTO.LogicTypeDTO("1", "type1");
        ParsingDTO.LogicInfoDTO logicInfo = new ParsingDTO.LogicInfoDTO(
            List.of(logicBucket), header, logicType, "logic1", "parsingLogic"
        );
        ParsingDTO.SelectedBucketDTO.BucketsDTO bucket = 
            new ParsingDTO.SelectedBucketDTO.BucketsDTO("name1", "1", "10");
        ParsingDTO.SelectedBucketDTO selectedBucket = new ParsingDTO.SelectedBucketDTO(
            "module1", "moduleName1", List.of(bucket)
        );
        
        ParsingDTO dto = new ParsingDTO(
            "1", "node1", "pipeline1", "prevNode1", "index1", 
            true, "query", "chunkType", "oem1", parser, 
            List.of(selectedBucket), List.of(logicInfo)
        );
        
        ResponseDTO expectedResponse = new ResponseDTO(true, "Node saved", null);
        when(parsingLogicService.saveParsingNode(dto)).thenReturn(expectedResponse);
        
        ResponseEntity<?> response = dataParsingController.saveParsingNode(dto);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService).saveParsingNode(dto);
    }

    @Test
    public void testRemoveLogic_Success() {
        RemoveLogicDTO dto = new RemoveLogicDTO(
            "logic1", List.of("bucket1", "bucket2"), "node1", "pipeline1"
        );
        
        ResponseDTO expectedResponse = new ResponseDTO(true, "Logic removed", null);
        when(parsingLogicService.removeLogic(dto)).thenReturn(expectedResponse);
        
        ResponseEntity<?> response = dataParsingController.removeLogic(dto);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(parsingLogicService).removeLogic(dto);
    }

}