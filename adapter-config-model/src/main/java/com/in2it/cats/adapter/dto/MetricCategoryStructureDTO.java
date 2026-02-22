package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MetricCategoryStructureDTO {
	
	@JsonProperty("metric_category_name")
    private String metricCategoryName;

	@JsonProperty("metric_types")
    private List<String> metricTypes;

}
