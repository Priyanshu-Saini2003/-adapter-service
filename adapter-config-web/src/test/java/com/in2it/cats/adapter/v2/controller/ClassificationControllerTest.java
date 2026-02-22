package com.in2it.cats.adapter.v2.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationDataPreviewRequestDTO;
import com.in2it.cats.adapter.v2.dto.ClassificationResultDTO;
import com.in2it.cats.adapter.v2.dto.ClassifyDTO;
import com.in2it.cats.adapter.v2.service.ClassifictionService;

public class ClassificationControllerTest {

	@Mock
	ClassifictionService classificationService; 
	
	@InjectMocks
	ClassificationController classificationController;
	
	private ResponseDTO responseDTO;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this); // initialize mocks
		responseDTO = new ResponseDTO(true, new HashMap<>(), null);
	}

    @Test
    void testGetSchemaDataPreview() {
        ClassificationDataPreviewRequestDTO dto = new ClassificationDataPreviewRequestDTO("abc", "def", "ghi", "hij");
        when(classificationService.getSchemaDataPreview(any())).thenReturn(responseDTO);

        ResponseEntity<ResponseDTO> response = classificationController.getSchemaDataPreview(dto);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(responseDTO, response.getBody());
    }

    @Test
    void testViewEventClassification() {
        when(classificationService.viewEventClassification(anyString(), anyString())).thenReturn(responseDTO);

        ResponseEntity<ResponseDTO> response = classificationController.viewEventClassification("id123", "schema_name");

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(responseDTO, response.getBody());
    }

    @Test
    void testDataClassification() {
        ClassifyDTO dto = new ClassifyDTO();
        when(classificationService.dataClassification(any())).thenReturn(responseDTO);

        ResponseEntity<ResponseDTO> response = classificationController.dataClassification(dto);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(responseDTO, response.getBody());
    }

    @Test
    void testGetClassificationResult() {
        ClassificationResultDTO resultDTO = new ClassificationResultDTO();
        when(classificationService.getClassificationResult(any())).thenReturn(responseDTO);

        ResponseEntity<ResponseDTO> response = classificationController.getClassificationResult(resultDTO);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(responseDTO, response.getBody());
    }
    
}
