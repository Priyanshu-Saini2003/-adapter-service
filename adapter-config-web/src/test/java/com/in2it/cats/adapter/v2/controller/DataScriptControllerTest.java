package com.in2it.cats.adapter.v2.controller;

import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.DataScriptDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.ValidateScriptRequestDTO;
import com.in2it.cats.adapter.v2.service.DataScriptService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataScriptControllerTest {

    @Mock
    private DataScriptService dataScriptService;

    @InjectMocks
    private DataScriptController dataScriptController;

    @Test
    void testGetSourceDataWithTimestamp() {

        CustomIndexDataRequestDTO requestDTO = new CustomIndexDataRequestDTO();
        ResponseDTO mockResponse = new ResponseDTO(true, "timestamp-data", null);

        when(dataScriptService.getSourceDataWithTimestamp(requestDTO))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseDTO> response =
                dataScriptController.getSourceDataWithTimestamp(requestDTO);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("timestamp-data", response.getBody().getData());

        verify(dataScriptService).getSourceDataWithTimestamp(requestDTO);
    }

    @Test
    void testGetScriptedData() {

        String nodeId = "node-1";

        ResponseDTO mockResponse = new ResponseDTO(true, "scripted-data", null);

        when(dataScriptService.getScriptedData(nodeId, 1, 10))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseDTO> response =
                dataScriptController.getScriptedData(nodeId, 1, 10);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("scripted-data", response.getBody().getData());

        verify(dataScriptService).getScriptedData(nodeId, 1, 10);
    }

    @Test
    void testGetAllScriptLanguages() {

        ResponseDTO mockResponse = new ResponseDTO(true, "languages", null);

        when(dataScriptService.getAllScriptLanguages())
                .thenReturn(mockResponse);

        ResponseEntity<ResponseDTO> response = dataScriptController.getAllScriptLanguages();

        assertEquals(200, response.getStatusCode().value());
        assertEquals("languages", response.getBody().getData());

        verify(dataScriptService).getAllScriptLanguages();
    }

    @Test
    void testValidateScript() {

        ValidateScriptRequestDTO validateDTO = new ValidateScriptRequestDTO();
        ResponseDTO mockResponse = new ResponseDTO(true, "validated", null);

        when(dataScriptService.validateScript(validateDTO))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseDTO> response =
                dataScriptController.validateScript(validateDTO);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("validated", response.getBody().getData());

        verify(dataScriptService).validateScript(validateDTO);
    }

    @Test
    void testTestAndRunScript() {

        ValidateScriptRequestDTO requestDTO = new ValidateScriptRequestDTO();
        ResponseDTO mockResponse = new ResponseDTO(true, "run-success", null);

        when(dataScriptService.testAndRunScript(requestDTO))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseDTO> response =
                dataScriptController.testAndRunScript(requestDTO);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("run-success", response.getBody().getData());

        verify(dataScriptService).testAndRunScript(requestDTO);
    }

    @Test
    void testSaveScriptDetails() {

        DataScriptDTO dto = new DataScriptDTO();
        ResponseDTO mockResponse = new ResponseDTO(true, "saved", null);

        when(dataScriptService.saveScriptDetails(dto))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseDTO> response =
                dataScriptController.saveScriptDetails(dto);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("saved", response.getBody().getData());

        verify(dataScriptService).saveScriptDetails(dto);
    }
}
