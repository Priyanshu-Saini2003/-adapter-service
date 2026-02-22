package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class QueryPreviewRequestDTO {
	
	
	@NotNull(message = "schema name must not be null")
	@NotEmpty(message = "schema name must not be empty")
	@JsonProperty("schema_name")
	private String schemaName;
	
	@NotNull(message = "query must not be null")
	@NotEmpty(message = "query must not be empty")
	private String query;
	
	@JsonProperty("is_clear_condition")
	private boolean isClearCondition;
	
	@JsonProperty("wait_time")
	private int waitTime;
	
	@JsonProperty("wait_time_unit")
	private String waitTimeUnit;
	
	private String logic;
	
	private int occurrence;
	
}
