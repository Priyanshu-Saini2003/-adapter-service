package com.in2it.cats.adapter.v2.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.service.PipelineserviceV2;

public class PiplineSeviceControllerV2Test {

	@Mock
	PipelineserviceV2  piplineService;
	
	@InjectMocks
	PiplineSeviceControllerV2  piplineSeviceControllerV2;
	
	private ResponseDTO responseDTO;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this); // initialize mocks
		responseDTO = new ResponseDTO(true, new HashMap<>(), null);
	}
	
    @Test
    void testSavePipeline() {
        PipelineDTO pipelineDTO = new PipelineDTO();
        Boolean isClone = true;

        when(piplineService.savePipeline(any(PipelineDTO.class), eq(isClone))).thenReturn(responseDTO);

        ResponseEntity<ResponseDTO> response = piplineSeviceControllerV2.savePipeline(pipelineDTO, isClone);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(responseDTO, response.getBody());
    }

    @Test
    void testSavePipelineWithDefaultIsClone() {
        PipelineDTO pipelineDTO = new PipelineDTO();

        when(piplineService.savePipeline(any(PipelineDTO.class), eq(false))).thenReturn(responseDTO);

        ResponseEntity<ResponseDTO> response = piplineSeviceControllerV2.savePipeline(pipelineDTO, false);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(responseDTO, response.getBody());
    }
    
}
