package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AvailableSchemasDTO {

	@JsonProperty("pipeline_id")
	private String pipelineId;
	@JsonProperty("previous_node_id")
	private String previousNodeId;
	@JsonProperty("search_key")
	private String searchKey;
}
