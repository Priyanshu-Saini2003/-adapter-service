package com.in2it.cats.adapter.v2.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.service.AdapterServiceV2;

@ExtendWith(MockitoExtension.class)
public class AdapterControllerV2Test {

    @Mock
    private AdapterServiceV2 adapterServiceV2;

    @InjectMocks
    private AdapterControllerV2 adapterControllerV2;

    @Test
    public void testGetDomain_Success() {
        List<String> mockDomains = List.of("Network", "Security", "Storage");

        when(adapterServiceV2.getDomains()).thenReturn(new ResponseDTO(true, mockDomains, null));

        ResponseEntity<?> response = adapterControllerV2.getDomain();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(adapterServiceV2, times(1)).getDomains();
    }

    @Test
    public void testGetDomain_EmptyResponse() {
        when(adapterServiceV2.getDomains()).thenReturn(new ResponseDTO(true, List.of(), null));

        ResponseEntity<?> response = adapterControllerV2.getDomain();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(adapterServiceV2, times(1)).getDomains();
    }

    @Test
    public void testGetSubdomain_Success() {
        String domain = "Network";
        List<String> mockSubdomains = List.of("Routing", "Switching", "Firewall");

        when(adapterServiceV2.getSubDomains(domain)).thenReturn(new ResponseDTO(true, mockSubdomains, null));

        ResponseEntity<?> response = adapterControllerV2.getSubdomain(domain);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new ResponseDTO(true, mockSubdomains, null), response.getBody());
        verify(adapterServiceV2, times(1)).getSubDomains(domain);
    }

    @Test
    public void testGetSubdomain_EmptyDomain() {
        String domain = "";
        when(adapterServiceV2.getSubDomains(domain)).thenReturn(new ResponseDTO(true, List.of(), null));

        ResponseEntity<?> response = adapterControllerV2.getSubdomain(domain);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(adapterServiceV2, times(1)).getSubDomains(domain);
    }

    @Test
    public void testGetOEM_Success() {
        // Test data
        String domain = "Network";
        String subDomain = "Routing";
        List<String> mockOEMs = List.of("Cisco", "Juniper", "Arista");

        when(adapterServiceV2.getOEM(domain, subDomain)).thenReturn(new ResponseDTO(true, mockOEMs, null));

        ResponseEntity<?> response = adapterControllerV2.getOEM(domain, subDomain);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new ResponseDTO(true, mockOEMs, null), response.getBody());
        verify(adapterServiceV2, times(1)).getOEM(domain, subDomain);
    }

    @Test
    public void testGetOEM_EmptyResponse() {

        String domain = "Unknown";
        String subDomain = "Unknown";

        when(adapterServiceV2.getOEM(domain, subDomain)).thenReturn(new ResponseDTO(true, List.of(), null));

        ResponseEntity<?> response = adapterControllerV2.getOEM(domain, subDomain);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(adapterServiceV2, times(1)).getOEM(domain, subDomain);
    }

    @Test
    public void testGetLogCategory_Success() {
        String domain = "Security";
        String subDomain = "Firewall";
        String oem = "Palo Alto";
        List<String> mockCategories = List.of("Traffic", "Threat", "System");

        when(adapterServiceV2.getLogCategory(domain, subDomain, oem)).thenReturn(new ResponseDTO(true, mockCategories, null));

        ResponseEntity<?> response = adapterControllerV2.getLogCategory(domain, subDomain, oem);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new ResponseDTO(true, mockCategories, null), response.getBody());
        verify(adapterServiceV2, times(1)).getLogCategory(domain, subDomain, oem);
    }

    @Test
    public void testGetLogCategory_EmptyResponse() {
        String domain = "Unknown";
        String subDomain = "Unknown";
        String oem = "Unknown";

        when(adapterServiceV2.getLogCategory(domain, subDomain, oem)).thenReturn(new ResponseDTO(true, List.of(), null));

        ResponseEntity<?> response = adapterControllerV2.getLogCategory(domain, subDomain, oem);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(adapterServiceV2, times(1)).getLogCategory(domain, subDomain, oem);
    }
}