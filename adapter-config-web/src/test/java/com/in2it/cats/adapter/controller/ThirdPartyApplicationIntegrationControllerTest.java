package com.in2it.cats.adapter.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.adapter.service.ITSMService;

@ExtendWith(MockitoExtension.class)
public class ThirdPartyApplicationIntegrationControllerTest {
	@InjectMocks
	private ThirdPartyApplicationIntegrationController thirdPartyApplicationIntegrationController;
	
	@Mock
    private ITSMService itsmService;
	
	@Test
    void saveRequestInfo_returnsOkAndMessage() {
        Map<String, Object> reqMap = new HashMap<>();
        reqMap.put("key", "value");

        when(itsmService.saveInfo(reqMap)).thenReturn("Saved Successfully");

        ResponseEntity<String> response = thirdPartyApplicationIntegrationController.saveRequestInfo(reqMap);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Saved Successfully", response.getBody());

        verify(itsmService).saveInfo(reqMap);
    }

}
