package com.in2it.cats.adapter.v2.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.AlertFilterDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.AlertDefinitionDTO;
import com.in2it.cats.adapter.v2.dto.EventClassificationIdsDTO;
import com.in2it.cats.adapter.v2.service.AlertService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/v2/alert")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping("/filter-headers-and-value")
    @Operation(summary = "${filter-headers-and-value}")
    ResponseEntity<ResponseDTO> filterHeadersAndValues(@RequestParam String key, @RequestParam(required = false) String searchValue) {
        return ResponseEntity.ok(alertService.filterComponentByKey(key,searchValue));
    }


    @GetMapping("/filter-headers")
    @Operation(summary = "${filter-headers}")
    ResponseEntity<ResponseDTO> filterHeaders() {
        return ResponseEntity.ok(alertService.getAvailableFilterKeysWithCounts());
    }

    @PostMapping("/event-classification-query")
    @Operation(summary = "${event.classification.query}")
    ResponseEntity<ResponseDTO> getEventClassificationQuery(@RequestBody EventClassificationIdsDTO eventClassificationIdsDTO){
    	
    	  return ResponseEntity.ok(alertService.getEventClassificationQuery(eventClassificationIdsDTO));
    	
    }
    
	@Operation(summary="${acton.alert}")
	@GetMapping("/action-alert")
	ResponseEntity<ResponseDTO> getAllActionAlert(){
		
		return ResponseEntity.ok(alertService.getAllActionAlert());
		
	}
	
	@Operation(summary="${acton.alert.tool}")
	@GetMapping("/action-alert-tool")
	ResponseEntity<ResponseDTO> getAllActionAlertTool(@RequestParam String alertAction){

		return ResponseEntity.ok(alertService.getAllActionAlertTool(alertAction));
		
	}

    @PostMapping("/save/alert-definition")
    @Operation(summary = "${save.alert-definition}")
    ResponseEntity<ResponseDTO> saveAlertDefinition(@Validated @RequestBody AlertDefinitionDTO alertDefinitionDTO) {
        return ResponseEntity.ok(alertService.saveAlertDefinition(alertDefinitionDTO));
    }

    @PostMapping("/get-event-classification")
    @Operation(summary = "${get-event-classification}")
    ResponseEntity<ResponseDTO> eventClassificationList(@RequestBody AlertFilterDTO alertFilterDTO) {
        return ResponseEntity.ok(alertService.getEventClassificationList(alertFilterDTO));
    }

    @GetMapping("/check-unique-alert-name")
    @Operation(summary = "${check-unique-alert-name}")
    ResponseEntity<ResponseDTO> checkUniqueAlertName(@RequestParam(required = true) String alertName) {
        return ResponseEntity.ok(alertService.checkUniqueAlertName(alertName));
    }
    @PostMapping("/get-define-alert-clear-logic")
    @Operation(summary = "${define-alert-clear-logic}")
    ResponseEntity<ResponseDTO> alertClearLogic(@RequestBody EventClassificationIdsDTO eventClassificationIdsDTO) {
        return ResponseEntity.ok(alertService.getAlertClearLogic(eventClassificationIdsDTO));
    }


    @GetMapping("/alert-definitions")
    @Operation(summary = "${alert-definitions}")
    ResponseEntity<ResponseDTO> alertDefinitions(@RequestParam(defaultValue = "0") int  page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String searchValue) {
        return ResponseEntity.ok(alertService.getAlertDefinition(page,size,searchValue));
    }

	@GetMapping("/time-unit-dropdown")
	@Operation(summary = "${unit.dropdown}")
	public ResponseEntity<ResponseDTO> timeUnitDropdown() {
		return ResponseEntity.ok(alertService.timeUnitDropdown());
	}

	@GetMapping("/integration-dropdown")
	@Operation(summary = "${integration.dropdown}")
	public ResponseEntity<ResponseDTO> integrationDropdown(@RequestParam String tool,@RequestParam(name = "workwlow_type") String workflowType) {
		return ResponseEntity.ok(alertService.integrationDropdown(workflowType, tool));
	}
	
	@GetMapping("/workflow-type-dropdown")
	@Operation(summary = "${work.flow.type.dropdown}")
	public ResponseEntity<ResponseDTO> workflowTypeDropdown(String tool) {
		return ResponseEntity.ok(alertService.workflowTypeDropdown(tool));
	}
	
	@GetMapping("/integration-dropdown-data")
	@Operation(summary = "${integration.dropdown.data}")
	public ResponseEntity<ResponseDTO> integrationDropdownData(@RequestParam String integrationName, @RequestParam String schemaName) {
		return ResponseEntity.ok(alertService.integrationDropdownData(integrationName, schemaName));
	}

    @GetMapping("/alert-by-id")
    @Operation(summary = "${alert.by.id}")
    public ResponseEntity<ResponseDTO> getAlertById(String id){
        return ResponseEntity.ok(alertService.getAlertById(id));
    }

    @Operation(summary="${list.of.runbook}")
    @GetMapping("/list-of-runbook")
    ResponseEntity<ResponseDTO> getAllRunbookListBySchemaName(@RequestParam(required = true, name="schemaName") String schemaName){

        return ResponseEntity.ok(alertService.getAllRunbookListBySchemaName(schemaName));

    }
}
