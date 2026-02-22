package com.in2it.cats.adapter.v2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class InegrationToolDTO {

	private String name; 
	private String icon;
	@JsonProperty("integration_domain_name")
	private String integrationDomainName;
	@JsonProperty("alert_action")
	private String alertAction;
}
