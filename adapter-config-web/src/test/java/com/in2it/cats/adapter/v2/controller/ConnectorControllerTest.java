package com.in2it.cats.adapter.v2.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.service.ConnectorService;
import com.in2it.cats.adapter.v2.dto.ApiConnectionConfig;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ConnectorControllerTest {

    @Mock
    private ConnectorService connectorService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private ConnectorController connectorController;

    ConnectorControllerTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testConnection_Success() throws Exception {
        ApiConnectionConfig config = new ApiConnectionConfig();
        config.setUrl("http://example.com");
        config.setMethod("GET");
        config.setContentType(MediaType.APPLICATION_JSON_VALUE);
        config.setTimeout(5000);
        config.setProtocol("HTTPS");

        String configJson = "{\"url\":\"http://examplevalid.com\",\"method\":\"GET\"}";

        MockMultipartFile trustStoreFile =
                new MockMultipartFile("trustStoreFile", "trust.jks", "application/octet-stream", "dummy".getBytes());
        MockMultipartFile keyStoreFile =
                new MockMultipartFile("keyStoreFile", "key.jks", "application/octet-stream", "dummy".getBytes());
        MockMultipartFile customCertificate =
                new MockMultipartFile("customCertificate", "certificate.pem", "application/x-pem-file", "cert".getBytes());

        when(objectMapper.readValue(configJson, ApiConnectionConfig.class)).thenReturn(config);

        Map<String, Object> data = new HashMap<>();
        data.put("isSuccess", true);
        ResponseDTO serviceResponse = new ResponseDTO(true, data, null);
        when(connectorService.testConnection(eq(config), any(), any(), any())).thenReturn(serviceResponse);

        ResponseEntity<ResponseDTO> responseEntity = connectorController.testConnection(configJson, trustStoreFile, keyStoreFile, customCertificate);

        assertNotNull(responseEntity);
        assertEquals(200, responseEntity.getStatusCode().value());
        ResponseDTO responseBody = responseEntity.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.isSuccess());
        assertEquals("Connection test Successful", responseBody.getData());
    }

    @Test
    void testConnection_Failure() throws Exception {
        ApiConnectionConfig config = new ApiConnectionConfig();
        String configJson = "{\"url\":\"http://exampleinvalid.com\",\"method\":\"GET\"}";

        when(objectMapper.readValue(configJson, ApiConnectionConfig.class)).thenReturn(config);

        Map<String, Object> data = new HashMap<>();
        data.put("isSuccess", false);
        ResponseDTO failedResponse = new ResponseDTO(false, data, null);
        when(connectorService.testConnection(eq(config), any(), any(), any())).thenReturn(failedResponse);

        ResponseEntity<ResponseDTO> responseEntity =
                connectorController.testConnection(configJson, null, null, null);

        assertNotNull(responseEntity);
        ResponseDTO responseBody = responseEntity.getBody();
        assertNotNull(responseBody);
        assertFalse(responseBody.isSuccess());
        assertEquals("Connection Failed", responseBody.getData());
    }

    @Test
    void testConnection_Exception() throws Exception {
        String invalidJson = "{invalidJson}";

        when(objectMapper.readValue(invalidJson, ApiConnectionConfig.class))
                .thenThrow(new RuntimeException("Invalid JSON"));

        ResponseEntity<ResponseDTO> responseEntity =
                connectorController.testConnection(invalidJson, null, null, null);

        assertNotNull(responseEntity);
        ResponseDTO responseBody = responseEntity.getBody();
        assertNotNull(responseBody);
        assertFalse(responseBody.isSuccess());
        assertTrue(responseBody.getData().toString().contains("Connection Failed"));
    }
}
