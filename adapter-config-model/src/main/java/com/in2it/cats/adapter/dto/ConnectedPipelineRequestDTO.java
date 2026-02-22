package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConnectedPipelineRequestDTO {
	
	@NotEmpty(message = "Warehouse id can not be empty")
	@NotNull(message = "Warehouse id can not be null")
	@JsonProperty("warehouse_id")
	private String warehouseId;
	
	@JsonProperty("pipeline_id")
	private String pipelineId;

}
