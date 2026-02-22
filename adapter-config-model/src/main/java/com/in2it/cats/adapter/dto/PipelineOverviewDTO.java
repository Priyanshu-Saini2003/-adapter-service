package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PipelineOverviewDTO {

	@JsonProperty("pipeline_id")
	@NotBlank(message = "Pipeline Id must not be blank ")
	@NotNull(message = "Pipeline Id must not be null")
	private String pipelineId;
	
	@JsonProperty("node_id")
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	private String nodeId;
	
}


