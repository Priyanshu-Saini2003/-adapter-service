package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class HeaderInfoDTO {
	
	@JsonProperty("fieldName")
	private String fieldName;
	
	@JsonProperty("headerName")
	private String headerName;
	
	@JsonProperty("active")
	private boolean isActive;

}
