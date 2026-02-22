package com.in2it.cats.adapter.v2.controller;

import com.in2it.cats.adapter.dto.ConnectedPipelineRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.WarehouseSchemaRequestDTO;
import com.in2it.cats.adapter.v2.service.DataWarehouseService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataWarehouseControllerTest {

    @Mock
    private DataWarehouseService dataWarehouseService;

    @InjectMocks
    private DataWarehouseController dataWarehouseController;

    @Test
    void testGetDataWarehouseMetrics() {

        ResponseDTO mockResponse = new ResponseDTO(true, "metrics-data", null);

        when(dataWarehouseService.getDataWarehouseMetrics()).thenReturn(mockResponse);

        ResponseEntity<ResponseDTO> response = dataWarehouseController.getDataWarehouseMetrics();

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
        assertEquals("metrics-data", response.getBody().getData());

        verify(dataWarehouseService).getDataWarehouseMetrics();
    }

    @Test
    void testGetConnectedPipelines() {

        ConnectedPipelineRequestDTO requestDTO = new ConnectedPipelineRequestDTO();
        ResponseDTO mockResponse = new ResponseDTO(true, "pipeline-list", null);

        when(dataWarehouseService.getConnectedPipelines(requestDTO, 0, 10))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseDTO> response =
                dataWarehouseController.getConnectedPipelines(requestDTO, 0, 10);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
        assertEquals("pipeline-list", response.getBody().getData());

        verify(dataWarehouseService).getConnectedPipelines(requestDTO, 0, 10);
    }

    @Test
    void testGetSchemasOfWarehouse() {

        WarehouseSchemaRequestDTO requestDTO = new WarehouseSchemaRequestDTO();
        ResponseDTO mockResponse = new ResponseDTO(true, "schema-data", null);

        when(dataWarehouseService.getSchemasOfWarehouse(requestDTO, 0, 10))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseDTO> response =
                dataWarehouseController.getSchemasOfWarehouse(requestDTO, 0, 10);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
        assertEquals("schema-data", response.getBody().getData());

        verify(dataWarehouseService).getSchemasOfWarehouse(requestDTO, 0, 10);
    }

    @Test
    void testGetSchemaDetails() {

        String warehouseId = "WH-001";
        String schemaName = "events";

        ResponseDTO mockResponse = new ResponseDTO(true, "schema-details", null);

        when(dataWarehouseService.getSchemaDetails(warehouseId, schemaName))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseDTO> response =
                dataWarehouseController.getSchemaDetails(warehouseId, schemaName);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isSuccess());
        assertEquals("schema-details", response.getBody().getData());

        verify(dataWarehouseService).getSchemaDetails(warehouseId, schemaName);
    }
}
