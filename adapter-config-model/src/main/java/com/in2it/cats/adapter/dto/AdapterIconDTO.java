package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AdapterIconDTO {

	private String id;
	
	@JsonProperty("icon_name")
	private String iconName;
	
	@JsonProperty("icon_url")
	private String iconUrl;
}
