package com.in2it.cats.adapter.v2.controller;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.adapter.dto.OpenTicketRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.service.ActionExecuterService;

@ExtendWith(MockitoExtension.class)
public class ActionExecuterControllerTest {
	
	@Mock 
	private ActionExecuterService actionExecuterService;
	@InjectMocks
	private ActionExecuterController actionExecuterController;
	
	@Test
	void testopenTicket_Success()
	{
		OpenTicketRequestDTO openTicketRequestDTO = new OpenTicketRequestDTO();
		openTicketRequestDTO.setAlertActions("vd");
		openTicketRequestDTO.setAlertId("GPN_1023_HUN");
		when(actionExecuterService.openTicket(openTicketRequestDTO)).thenReturn(new ResponseDTO(true,"ububu",null));
		ResponseEntity<ResponseDTO> response = actionExecuterController.openTicket(openTicketRequestDTO);
		verify(actionExecuterService, times(1)).openTicket(openTicketRequestDTO);
	}
	
	@Test
	void testopenTicket_Empty()
	{
		OpenTicketRequestDTO openTicketRequestDTO = new OpenTicketRequestDTO();
		when(actionExecuterService.openTicket(openTicketRequestDTO)).thenReturn(new ResponseDTO(true," ",null));
		ResponseEntity<ResponseDTO> response = actionExecuterController.openTicket(openTicketRequestDTO);
		verify(actionExecuterService, times(1)).openTicket(openTicketRequestDTO);
	}

}
