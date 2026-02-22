package com.in2it.cats.adapter.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.adapter.dto.AvailableSchemasDTO;
import com.in2it.cats.adapter.dto.CustomSchemaDTO;
import com.in2it.cats.adapter.dto.DataMapperDTO;
import com.in2it.cats.adapter.dto.DataPreviewDTO;
import com.in2it.cats.adapter.dto.MergeMapperTransformationDTO;
import com.in2it.cats.adapter.dto.PreviewDataRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SchemaListRequestDTO;
import com.in2it.cats.adapter.dto.SelectHeadersDTO;
import com.in2it.cats.adapter.dto.SelectedMapperInfoRequestDTO;
import com.in2it.cats.adapter.dto.SplitMapperTransformationDTO;
import com.in2it.cats.adapter.dto.WareHouseIndexRequestDTO;
import com.in2it.cats.adapter.dto.WarehousePreviewData;
import com.in2it.cats.adapter.service.DataMapperService;

@ExtendWith(MockitoExtension.class)
public class DataMapperControllerTest {

	@InjectMocks
	DataMapperController dataMapperController;
	
	@Mock
	private DataMapperService dataMapperService;
	
	private ResponseDTO responseDTO;
	
	 @BeforeEach
	    void setUp() {
//	        MockitoAnnotations.openMocks(this); // initialize mocks
	        responseDTO = new ResponseDTO(true, new HashMap<>(), null);
	    }
	 
	 
	 @Test
	 void testGetMasterSchemaList() {
	     SchemaListRequestDTO requestDTO = new SchemaListRequestDTO();
	     requestDTO.setSourceHeaders(List.of("header1", "header2"));

	     when(dataMapperService.getMasterSchemaList(anyList())).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.getMasterSchemaList(requestDTO);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }

	 @Test
	 void testSaveCustomSchema() {
	     CustomSchemaDTO customSchemaDTO = new CustomSchemaDTO(); // fill as needed

	     when(dataMapperService.saveCustomSchema(any(CustomSchemaDTO.class))).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.saveCustomSchema(customSchemaDTO);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }

	 @Test
	 void testGetSchemaDetails() {
	     when(dataMapperService.getSchemaDetails(anyString(), anyInt(), anyInt())).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.getSchemaDetails("test_schema", 0, 10);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }
	 
	 
	 @Test
	 void testGetSchemaHeaderDetails() {
	     when(dataMapperService.getSchemaHeaderDetails(anyString())).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.getSchemaHeaderDetails("test_schema");

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }
	 
	 @Test
	 void testGetMapperList() {
	     List<String> schemaNames = List.of("schema1", "schema2");

	     when(dataMapperService.getMapperList(anyList())).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.getMapperList(schemaNames);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }

	 @Test
	 void testGetDefaultHeaders() {
	     when(dataMapperService.getDefaultHeaders(anyInt(), anyInt())).thenReturn(responseDTO);

	     ResponseEntity<?> response = dataMapperController.getDefaultHeaders(0, 10);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }
	 @Test
	 void testIsUniqueSchemaName() {
	     when(dataMapperService.isUniqueAliasName(anyString())).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.isUniqueSchemaName("unique_schema");

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }
	 @Test
	 void testSplitOperation() {
	     SplitMapperTransformationDTO dto = new SplitMapperTransformationDTO(); // fill as needed

	     when(dataMapperService.splitOperation(any(SplitMapperTransformationDTO.class))).thenReturn(responseDTO);

	     ResponseEntity<?> response = dataMapperController.splitOperation(dto);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }

	 @Test
	 void testGetSourceHeader() {
	     when(dataMapperService.getSourceHeader(anyString(), anyString())).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.getSourceHeader("pipeline1", "node1");

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }
	 @Test
	 void testSaveDataMapper() {
	     DataMapperDTO dto = new DataMapperDTO(); // fill as needed

	     when(dataMapperService.saveDataMapper(any(DataMapperDTO.class))).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.saveDataMapper(dto);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }

	 @Test
		 void isSchemaNameExistsTest() {
		 when(dataMapperService.isSchemaNameExists(anyString())).thenReturn(responseDTO);
			
		   ResponseEntity<ResponseDTO> response = dataMapperController.isSchemaNameExists(anyString());

		     assertNotNull(response);
		     assertEquals(200, response.getStatusCodeValue());
		}
	 
	 @Test
	 void mergeOperationTest() {
		 MergeMapperTransformationDTO mapperTransformationDTO=new MergeMapperTransformationDTO();
		 
		 when(dataMapperService.mergeOperation(any(MergeMapperTransformationDTO.class))).thenReturn(responseDTO);
		 
		 ResponseEntity<?> response = dataMapperController.mergeOperation(mapperTransformationDTO);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }
	 
	 @Test
	 void testSelectedMapperInfo() {
	     SelectedMapperInfoRequestDTO requestDTO = new SelectedMapperInfoRequestDTO(); // Fill as needed

	     when(dataMapperService.selectedMapperInfo(any(SelectedMapperInfoRequestDTO.class))).thenReturn(responseDTO);

	     ResponseEntity<?> response = dataMapperController.selectedMapperInfo(requestDTO);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }

	 @Test
	 void testSchemaHeaders() {
	     SelectHeadersDTO dto = new SelectHeadersDTO(); // Fill as needed

	     when(dataMapperService.dataForSelectHeadersOnBasisOfSchema(any(SelectHeadersDTO.class))).thenReturn(responseDTO);

	     ResponseEntity<?> response = dataMapperController.schemaHeaders(dto);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }

	 @Test
	 void testDataPreviewForSchema() {
	     DataPreviewDTO dto = new DataPreviewDTO(); // Fill as needed

	     when(dataMapperService.dataPreviewForSchema(any(DataPreviewDTO.class))).thenReturn(responseDTO);

	     ResponseEntity<?> response = dataMapperController.dataPreviewForSchema(dto);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }

	 @Test
	 void testAvailableSchemasForSelection() {
	     AvailableSchemasDTO dto = new AvailableSchemasDTO(); // Fill as needed

	     when(dataMapperService.availableSchemasForSelection(any(AvailableSchemasDTO.class))).thenReturn(responseDTO);

	     ResponseEntity<?> response = dataMapperController.availableSchemasForSelection(dto);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }
	 @Test
	 void testCreateWarehouseSchema() {
	     WareHouseIndexRequestDTO dto = new WareHouseIndexRequestDTO(); // Fill as needed

	     when(dataMapperService.createWarehouseSchema(any(WareHouseIndexRequestDTO.class))).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.createWarehouseSchema(dto);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }
	 @Test
	 void testGetPreviewData() {
	     PreviewDataRequestDTO dto = new PreviewDataRequestDTO(); // Fill as needed

	     when(dataMapperService.getPreviewData(any(PreviewDataRequestDTO.class), anyInt(), anyInt())).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.getPreviewData(dto, 0, 10);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }
	 @Test
	 void testGetWarehouseIndexOverview() {
	     when(dataMapperService.getWarehouseIndexOverview(anyString(), anyInt(), anyInt())).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.getWarehouseIndexOverview("pipeline_id", 0, 10);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }
	 @Test
	 void testGetPreviewDataForWarehouse() {
	     WarehousePreviewData dto = new WarehousePreviewData(); // Fill as needed

	     when(dataMapperService.getPreviewDataForWareHouse(any(WarehousePreviewData.class), anyInt(), anyInt())).thenReturn(responseDTO);

	     ResponseEntity<ResponseDTO> response = dataMapperController.getPreviewDataForWarehouse(dto, 0, 10);

	     assertNotNull(response);
	     assertEquals(200, response.getStatusCodeValue());
	 }

}
