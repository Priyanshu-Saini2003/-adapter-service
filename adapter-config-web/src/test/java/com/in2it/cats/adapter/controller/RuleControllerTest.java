package com.in2it.cats.adapter.controller;

import com.in2it.cats.adapter.dto.HeaderSuggestionDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RuleAlarmDTO;
import com.in2it.cats.adapter.dto.RuleConditionDTO;
import com.in2it.cats.adapter.dto.RuleQueryDTO;
import com.in2it.cats.adapter.service.RulePostService;
import com.in2it.cats.adapter.service.RuleService;
import com.in2it.cats.adapter.service.TaskService;

import io.swagger.v3.oas.annotations.Operation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RuleControllerTest {

    @InjectMocks
    private RuleController ruleController;

    @Mock
    RuleService ruleService;

    @Mock
    RulePostService rulePostService;
    
    @Mock
    TaskService taskService;

    @Test
    public void testDataLakeDropdown() {
        Map<String, Object> serviceResponse = new HashMap<>();
        serviceResponse.put("datalakes", Arrays.asList("lake1", "lake2"));
        ResponseDTO expectedResponse = new ResponseDTO(true, serviceResponse, null);
        when(ruleService.getAllDataLakeDropdown()).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.dataLakeDropdown();
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(ruleService, times(1)).getAllDataLakeDropdown();
    }

    @Test
    public void testPipelineIdsWithDataLak() {
        List<String> dataLakeIds = Arrays.asList("lake1", "lake2");
        ResponseDTO expectedResponse = new ResponseDTO(true, Arrays.asList("pipeline1", "pipeline2"), null);
        when(ruleService.pipelineIdsWithDataLak(dataLakeIds)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.pipelineIdsWithDataLak(dataLakeIds);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(ruleService, times(1)).pipelineIdsWithDataLak(dataLakeIds);
    }

    @Test
    public void testGetAllbuilderModeDropdown() {
        ResponseDTO expectedResponse = new ResponseDTO(true, Arrays.asList("mode1", "mode2"), null);
        when(ruleService.getAllBuilderMode()).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.getAllbuilderModeDropdown();
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(ruleService, times(1)).getAllBuilderMode();
    }

    @Test
    public void testGetAllMetrices() {
        List<String> pipelineIds = Arrays.asList("pipeline1", "pipeline2");
        ResponseDTO expectedResponse = new ResponseDTO(true, Arrays.asList("metric1", "metric2"), null);
        when(ruleService.getAllMetrices(pipelineIds)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.getAllMetrices(pipelineIds);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(ruleService, times(1)).getAllMetrices(pipelineIds);
    }

    @Test
    public void testGetHeaderSuggestion() {
        HeaderSuggestionDTO headerSuggestionDTO = new HeaderSuggestionDTO();
        int size = 10;
        ResponseDTO expectedResponseDTO = new ResponseDTO(true, "Header suggestion data", null);
        when(ruleService.getHeaderSuggestion(headerSuggestionDTO, size)).thenReturn(expectedResponseDTO);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.getHeaderSuggestion(headerSuggestionDTO, size);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponseDTO, responseEntity.getBody());
        verify(ruleService, times(1)).getHeaderSuggestion(headerSuggestionDTO, size);
    }

    @Test
    public void testGetAllRuleTypes() {
        ResponseDTO expectedResponse = new ResponseDTO(true, Arrays.asList("type1", "type2"), null);
        when(ruleService.getAllRuleTypes()).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.getAllRuleTypes();
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(ruleService, times(1)).getAllRuleTypes();
    }

    @Test
    public void testIsUniqueRuleNameWhenUnique() {
        String uniqueRuleName = "UniqueRule";
        ResponseDTO expectedResponse = new ResponseDTO(true, true, null);
        when(ruleService.isUniqueRuleName(uniqueRuleName)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.isUniqueRuleName(uniqueRuleName);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(ruleService, times(1)).isUniqueRuleName(uniqueRuleName);
    }

    @Test
    public void testGetQueryPreviewData() {
        RuleQueryDTO queryDTO = new RuleQueryDTO();
        ResponseDTO expectedResponse = new ResponseDTO(true, "Query preview data", null);
        when(ruleService.getQueryPreviewData(queryDTO)).thenReturn(expectedResponse);
        ResponseDTO actualResponse = ruleController.getQueryPreviewData(queryDTO);
        assertEquals(expectedResponse, actualResponse);
        verify(ruleService, times(1)).getQueryPreviewData(queryDTO);
    }

    @Test
    public void testGetClassificationHeaders() {
        List<String> pipelineIds = Arrays.asList("pipeline1", "pipeline2");
        Map<String, Object> serviceResponse = new HashMap<>();
        serviceResponse.put("headers", Arrays.asList("header1", "header2"));
        ResponseDTO expectedResponse = new ResponseDTO(true, serviceResponse, null);
        when(ruleService.getClassificationHeaders(pipelineIds)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.getClassificationHeaders(pipelineIds);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(ruleService, times(1)).getClassificationHeaders(pipelineIds);
    }

    @Test
    public void testGetAlarmThresholdCondition() {
        Map<String, Object> serviceResponse = new HashMap<>();
        serviceResponse.put("condition", "High"); // Example key-value pair
        ResponseDTO expectedResponse = new ResponseDTO(true, serviceResponse, null);
        when(ruleService.getAlarmThresholdCondition()).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.getAlarmThresholdCondition();
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(ruleService, times(1)).getAlarmThresholdCondition();
    }

    @Test
    public void testGetRuleTemplateData() {
        String templateID = "template123";
        Map<String, Object> serviceResponse = new HashMap<>();
        serviceResponse.put("template", "Template data for editing");
        ResponseDTO expectedResponse = new ResponseDTO(true, serviceResponse, null);
        when(ruleService.getRuleTemplateData(templateID)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.getRuleTemplateData(templateID);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(ruleService, times(1)).getRuleTemplateData(templateID);
    }
    
    @Test
    public void testSaveAlarmAsTemplate() {
        RuleAlarmDTO ruleTemplateDTO = new RuleAlarmDTO();
        boolean isTemplate = true;
        String templateId = null;
        ResponseDTO expectedResponse = new ResponseDTO(true, "Alarm saved as template", null);
        when(rulePostService.saveAlarm(ruleTemplateDTO, isTemplate, templateId)).thenReturn(expectedResponse);
        ResponseEntity<ResponseDTO> responseEntity = ruleController.saveAlarm(ruleTemplateDTO, isTemplate, templateId);
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertEquals(expectedResponse, responseEntity.getBody());
        verify(rulePostService, times(1)).saveAlarm(ruleTemplateDTO, isTemplate, templateId);
    }
    
    
    @Test
    public void testGetAllConditions()
	{
    	RuleConditionDTO ruleConditionDTO=new RuleConditionDTO();
    	ResponseDTO expectedResponse = new ResponseDTO(true, new HashMap<>() , null);
		when(ruleService.getRuleConditions(ruleConditionDTO)).thenReturn(expectedResponse);
		ResponseEntity<ResponseDTO> allConditions = ruleController.getAllConditions(ruleConditionDTO);
		 assertEquals(HttpStatus.OK, allConditions.getStatusCode());
	}
    
    @Test
    public void testGetAlarmRules() 
    {
    	int pageNumber=0;
    	int pageSize=10;
    	String ruleName="abc";
    	ResponseDTO expectedResponse = new ResponseDTO(true, new HashMap<>() , null);
    	when(ruleService.getAlarmRules(pageNumber, pageSize, ruleName)).thenReturn(expectedResponse);
    	ResponseEntity<ResponseDTO> alarmRules = ruleController.getAlarmRules(pageNumber, pageSize, ruleName);
    	assertEquals(HttpStatus.OK, alarmRules.getStatusCode());
    }
    
    
    @Test
    public void testGetAlarmTemplates() {
    	
    	int pageNumber=0;
    	int pageSize=10;
    	String ruleName="abc";
    	ResponseDTO expectedResponse = new ResponseDTO(true, new HashMap<>() , null);
    	when(ruleService.getAlarmTemplates(pageNumber, pageSize, ruleName)).thenReturn(expectedResponse);
    	ResponseEntity<ResponseDTO> alarmTemplates = ruleController.getAlarmTemplates(pageNumber, pageSize, ruleName);
    	assertEquals(HttpStatus.OK, alarmTemplates.getStatusCode());
    }
    
    
    //@Test
	public void  testCreateRule() {
		String ruleId="abc";
		ResponseDTO expectedResponse = new ResponseDTO(true, new HashMap<>() , null);
		when(taskService.createTask(ruleId, null)).thenReturn(expectedResponse);
		ResponseEntity<ResponseDTO> rule = ruleController.createRule(ruleId);
		assertEquals(HttpStatus.OK, rule.getStatusCode());
	}


    @Test
	public void testScheduleRule() {
		String ruleId="abc";
        ResponseEntity<ResponseDTO> scheduleRule = ruleController.scheduleRule(ruleId,null);
        assertEquals(HttpStatus.OK, scheduleRule.getStatusCode());
	}
}
