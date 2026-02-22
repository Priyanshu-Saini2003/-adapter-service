package com.in2it.cats.adapter.v2.controller;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.IntegrationRequestDTO;
import com.in2it.cats.adapter.v2.service.ThirdPartyIntegrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ThirdPartyIntegrationControllerTest {

    @Mock
    private ThirdPartyIntegrationService integrationService;

    @InjectMocks
    private ThirdPartyIntegrationController integrationController;

    private ResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        responseDTO = new ResponseDTO(true, "Success", null);
    }

    @Test
    void testGetAllIntegrationDomain() {
        when(integrationService.getAllIntegrationDomain()).thenReturn(responseDTO);

        ResponseEntity<?> response = integrationController.getAllIntegrationDomain();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(responseDTO, response.getBody());
        verify(integrationService, times(1)).getAllIntegrationDomain();
    }

    @Test
    void testGetAllIntegrationTool() {
        when(integrationService.getAllIntegrationTool("Domain")).thenReturn(responseDTO);

        ResponseEntity<?> response = integrationController.getAllIntegrationTool("Domain");

        assertEquals(200, response.getStatusCode().value());
        verify(integrationService, times(1)).getAllIntegrationTool("Domain");
    }

    @Test
    void testGetAllIntegrationByToolName() {
        when(integrationService.getAllIntegrationBytoolName("ToolName")).thenReturn(responseDTO);

        ResponseEntity<?> response = integrationController.getAllIntegrationBytoolName("ToolName");

        assertEquals(200, response.getStatusCode().value());
        verify(integrationService, times(1)).getAllIntegrationBytoolName("ToolName");
    }

    @Test
    void testGetAllIntegrationByToolNameApi() {
        when(integrationService.getAllIntegrationBytoolNameApi("Integration1")).thenReturn(responseDTO);

        ResponseEntity<?> response = integrationController.getAllIntegrationBytoolNameApi("Integration1");

        assertEquals(200, response.getStatusCode().value());
        verify(integrationService, times(1)).getAllIntegrationBytoolNameApi("Integration1");
    }

    @Test
    void testSaveIntegration() {
        IntegrationRequestDTO request = new IntegrationRequestDTO();
        when(integrationService.saveIntegration(request)).thenReturn(responseDTO);

        ResponseEntity<?> response = integrationController.saveIntegration(request);

        assertEquals(200, response.getStatusCode().value());
        verify(integrationService, times(1)).saveIntegration(request);
    }

    @Test
    void testIsIntegrationNameUnique() {
        when(integrationService.isIntegrationNameUnique("IntegrationA")).thenReturn(responseDTO);

        ResponseEntity<ResponseDTO> response = integrationController.isExternalServiceNameUnique("IntegrationA");

        assertEquals(200, response.getStatusCode().value());
        verify(integrationService, times(1)).isIntegrationNameUnique("IntegrationA");
    }

    @Test
    void testGet3rdPartyIntegrationList() {
        when(integrationService.getIntegrationList(0, 10, null)).thenReturn(responseDTO);

        ResponseEntity<?> response = integrationController.get3rdPartyIntegrationList(0, 10, null);

        assertEquals(200, response.getStatusCode().value());
        verify(integrationService, times(1)).getIntegrationList(0, 10, null);
    }

    @Test
    void testDeleteIntegration() {
        when(integrationService.deleteIntegration("123")).thenReturn(responseDTO);

        ResponseEntity<?> response = integrationController.deleteIntegration("123");

        assertEquals(200, response.getStatusCode().value());
        verify(integrationService, times(1)).deleteIntegration("123");
    }

    @Test
    void testGetIntegrationById() {
        when(integrationService.getIntegrationById("123")).thenReturn(responseDTO);

        ResponseEntity<?> response = integrationController.getIntegrationById("123");

        assertEquals(200, response.getStatusCode().value());
        verify(integrationService, times(1)).getIntegrationById("123");
    }

    @Test
    void testGetAllIserveSeverity() {
        when(integrationService.getAllIserveSeverity()).thenReturn(responseDTO);

        ResponseEntity<ResponseDTO> response = integrationController.getAllIserveSeverity();

        assertEquals(200, response.getStatusCode().value());
        verify(integrationService, times(1)).getAllIserveSeverity();
    }
}
