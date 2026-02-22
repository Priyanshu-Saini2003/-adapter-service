package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataPipelinesDTO
{
	@JsonProperty("source_id")
	private String sourceId;
	@JsonProperty("pipeline_ids")
	private List<String> pipelineIds;
}

