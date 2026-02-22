package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataWarehousePreviewDTO {
	
	@JsonProperty("node_id")
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	private String nodeId;
	@JsonProperty("pipeline_id")
	private String pipelineId;
	private int size;
	private int page;
}
