package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class RuleQueryDTO {

	@JsonProperty("pipeline_ids")
	@NotEmpty(message = "Pipeline Id must not be empty")
	private List<String> pipelineIds;
	
	@JsonProperty("search_query")
	private ElasticSearchResponseDTO searchQuery;
	
	private int page;
	
	private int size;
	
}
