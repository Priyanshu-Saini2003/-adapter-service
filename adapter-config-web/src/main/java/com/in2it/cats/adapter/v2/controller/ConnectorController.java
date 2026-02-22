package com.in2it.cats.adapter.v2.controller;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.service.ConnectorService;
import com.in2it.cats.adapter.v2.dto.ApiConnectionConfig;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/connector")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@RequiredArgsConstructor
public class ConnectorController {

    private final ConnectorService connectorService;

    @Autowired
    private final ObjectMapper objectMapper;

    @Operation(summary = "${test.connection}")
    @PostMapping(value = "/test-connection", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseDTO> testConnection(@RequestPart("config") String configJson, @RequestPart(value = "trustStoreFile", required = false) MultipartFile trustStoreFile, @RequestPart(value = "keyStoreFile", required = false) MultipartFile keyStoreFile, @RequestPart(value = "customCertificate", required = false) MultipartFile customCertificate) {

        try {
            ApiConnectionConfig config = objectMapper.readValue(configJson, ApiConnectionConfig.class);
            ResponseDTO serviceResult = connectorService.testConnection(config, trustStoreFile, keyStoreFile, customCertificate);

            if (serviceResult != null && serviceResult.getData() instanceof Map<?, ?> data) {
                Object isSuccessObj = data.get("isSuccess");
                boolean isSuccess = isSuccessObj instanceof Boolean && (Boolean) isSuccessObj;
                String message = isSuccess ? "Connection test Successful" : "Connection Failed";
                return ResponseEntity.ok(new ResponseDTO(isSuccess, message, null));
            } else {
                return ResponseEntity.ok(new ResponseDTO(false, "Connection Failed", null));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(new ResponseDTO(false, "Connection Failed: " + e.getMessage(), null));
        }
    }

}