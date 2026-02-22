package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetricsDTO {

	@JsonProperty("pipeline_id")
	private String pipelineId;
	@JsonProperty("metric_categories")
	private List<MetricCategoryDTO> metricCategories;
}
