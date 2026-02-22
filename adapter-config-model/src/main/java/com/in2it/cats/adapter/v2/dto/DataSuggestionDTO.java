package com.in2it.cats.adapter.v2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataSuggestionDTO {
	@JsonProperty("schema_name")
	private String schemaName;
	@JsonProperty("header_name")
	private String headerName;
}
