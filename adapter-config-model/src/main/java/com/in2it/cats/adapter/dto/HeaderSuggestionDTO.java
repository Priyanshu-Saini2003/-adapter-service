package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class HeaderSuggestionDTO {
	
	@JsonProperty("header_name")
	private String headerName;
	
	@JsonProperty("search_value")
	private String searchValue;
	
	@JsonProperty("pipeline_id")
	@NotEmpty(message = "Pipeline Id must not be empty")
	private List<String> pipelineId;

	@JsonProperty("after_key")
	private String afterKey;
}
