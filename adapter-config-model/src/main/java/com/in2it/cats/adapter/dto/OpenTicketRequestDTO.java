package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OpenTicketRequestDTO {
	
	private String alertId;
	private String alertActions;
	private String tool;
	private String workflowType;
	private String integration;
	private IntegrationTag integrationTag;

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class IntegrationTag{
		private String id;
		private String name;
	}


}
