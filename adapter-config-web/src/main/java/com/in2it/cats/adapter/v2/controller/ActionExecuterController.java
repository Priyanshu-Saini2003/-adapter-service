package com.in2it.cats.adapter.v2.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.in2it.cats.adapter.dto.OpenTicketRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.service.ActionExecuterService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;


@RestController
@RequestMapping("/v2/action-executor")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@RequiredArgsConstructor
public class ActionExecuterController {

	private final ActionExecuterService actionExecuterService;
	
	@Operation(summary = "${open.ticket}")
	@PostMapping("/open-ticket")
	public ResponseEntity<ResponseDTO> openTicket(@RequestBody OpenTicketRequestDTO openTicketRequestDTO) {

		return ResponseEntity.ok(actionExecuterService.openTicket(openTicketRequestDTO));
	}

	@Operation(summary = "${trigger.workflow}")
	@PostMapping("/trigger-workflow-by-runbook-id")
	public ResponseEntity<ResponseDTO> triggerWorkflowWithRunbookId(@RequestParam String alertId, @RequestParam String runbookId, @RequestParam String integrationId) {
		return ResponseEntity.ok(actionExecuterService.triggerWorkflowWithRunbookId(alertId, runbookId, integrationId));
	}

	@Operation(summary = "${open.ticket-by-alertid}")
	@PostMapping("/open-ticket-by-alert-id")
	public ResponseEntity<ResponseDTO> openTicketByAlertId(String  alertId) {

		return ResponseEntity.ok(actionExecuterService.openTicketByAlertId(alertId));
	}

}
