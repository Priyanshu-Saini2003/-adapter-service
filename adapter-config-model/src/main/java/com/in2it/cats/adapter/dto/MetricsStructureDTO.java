package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MetricsStructureDTO {
	
	@JsonProperty("pipeline_id")
	private String pipelineId;
	@JsonProperty("metric_categories")
	private List<MetricCategoryStructureDTO> metricCategories;

}
