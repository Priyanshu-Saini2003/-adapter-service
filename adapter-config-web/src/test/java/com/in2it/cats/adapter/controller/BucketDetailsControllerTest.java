package com.in2it.cats.adapter.controller;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.web.bind.annotation.RequestParam;

import com.in2it.cats.adapter.dto.BucketCreationDTO;
import com.in2it.cats.adapter.dto.BucketResponse;
import com.in2it.cats.adapter.dto.FirstLayerParsingDataRequestDTO;
import com.in2it.cats.adapter.dto.ParseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SecondLayerParserDTO;
import com.in2it.cats.adapter.service.BucketDetailsService;

@ExtendWith(MockitoExtension.class)
public class BucketDetailsControllerTest {

	@InjectMocks
	private BucketDetailsController bucketDetailsController;
	@Mock
	private BucketDetailsService bucketDetailsService;
	
	@Test
	public void testParseLog() {
		ParseDTO parseDto = new ParseDTO();
		parseDto.setNodeId("SampleNodeID");
		parseDto.setSearchParser(true);
		
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(bucketDetailsService.parseLog(parseDto)).thenReturn(mockResponse);
		ResponseEntity<?> response = bucketDetailsController.parseLog(parseDto);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testHeaderInfo() {
		String headerName= "SampleHeaderName";
		String nodeId= "SampleNodeId";
		
		ResponseDTO mockResponse = new ResponseDTO(true, new ArrayList<>(), null);
		when(bucketDetailsService.getHeaderInfo(headerName, nodeId)).thenReturn(mockResponse);
		ResponseEntity<?> response = bucketDetailsController.headerInfo(headerName, nodeId);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testSecondLayerParsing() {
		SecondLayerParserDTO secondLayerParserDTO = new SecondLayerParserDTO();
		secondLayerParserDTO.setGrokId("SampleGrokId");
		secondLayerParserDTO.setBucketName("SampleBucketName");
		
		ResponseDTO mockResponse = new ResponseDTO(true, "Second layer parsing applied successfully!", null);
		when(bucketDetailsService.secondLayerParse(secondLayerParserDTO)).thenReturn(mockResponse);
		ResponseEntity<?> response = bucketDetailsController.secondLayerParsing(secondLayerParserDTO);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testCreateBucket() {
		BucketCreationDTO bucketCreationDTO = new BucketCreationDTO();
		bucketCreationDTO.setNodeId("SampleNodeId");
		ResponseDTO mockResponse = new ResponseDTO(true, "Bucket created successfully.", null);
		when(bucketDetailsService.createBucket(bucketCreationDTO)).thenReturn(mockResponse);
		ResponseEntity<?> response = bucketDetailsController.createBucket(bucketCreationDTO);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
	@Test
	public void testGetFirstLevelParsingData() {
		FirstLayerParsingDataRequestDTO firstLayerParsingDataRequestDTO = new FirstLayerParsingDataRequestDTO();
		firstLayerParsingDataRequestDTO.setNodeId("SampleNodeId");
		firstLayerParsingDataRequestDTO.setPage(2);
		ResponseDTO mockResponse = new ResponseDTO(true, new HashMap<>(), null);
		when(bucketDetailsService.getFirstLayerParsingData(firstLayerParsingDataRequestDTO)).thenReturn(mockResponse);
		ResponseEntity<?> response = bucketDetailsController.getFirstLevelParsingData(firstLayerParsingDataRequestDTO);
		assertNotNull(response);
		assertEquals(200, response.getStatusCode().value());
	}
	
}
