package com.in2it.cats.adapter.v2.service;

import com.in2it.cats.adapter.dto.OpenTicketRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;

public interface ActionExecuterService {
	
	public ResponseDTO openTicket(OpenTicketRequestDTO openTicketRequestDTO);

	ResponseDTO triggerWorkflowWithRunbookId(String alertId, String runbookId, String integrationId);

	ResponseDTO openTicketByAlertId(String alertId);
}
