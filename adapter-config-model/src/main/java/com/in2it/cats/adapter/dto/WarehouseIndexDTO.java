package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WarehouseIndexDTO {

	@JsonProperty("connection_id")
	String connectionId;
	@JsonProperty("previous_node_id")
	@NotBlank(message = "Previous node Id must not be blank ")
	@NotNull(message = "Previous node Id must not be null")
	private String previousNodeId;
	
	@JsonProperty("warehouse_id")
	private String warehouseId;

	@JsonProperty("node_id")
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	private String nodeId;

	@JsonProperty("pipeline_id")
	@NotBlank(message = "Pipeline Id must not be blank ")
	@NotNull(message = "Pipeline Id must not be null")
	private String pipelineId;
	
	@JsonProperty("indices")
	private List<IndicesDTO> indices;
	
	@JsonProperty("friendly_name")
	@NotBlank(message = "User friendly index name must not be blank ")
	@NotNull(message = "User friendly index name must not be null")
	private String friendlyName;


}
