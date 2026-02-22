package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataPipelinesStructureDTO {
	
	@JsonProperty("source_id")
	private String sourceId;
	@JsonProperty("pipeline_ids")
	private List<String> pipelineIds;

}
