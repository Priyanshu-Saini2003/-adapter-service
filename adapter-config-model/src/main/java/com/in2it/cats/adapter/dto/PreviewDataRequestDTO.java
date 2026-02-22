package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreviewDataRequestDTO {
	
	@NotBlank(message = "Pipeline Id must not be blank ")
	@NotNull(message = "Pipeline Id must not be null")
	@JsonProperty("pipeline_id")
	private String pipelineId;
	
	
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	@JsonProperty("node_id")
	private String nodeId;
	
	
	@NotBlank(message = "Schema name must not be blank ")
	@NotNull(message = "Schema name must not be null")
	@JsonProperty("schema_name")
	private String schemaName;
		

}
