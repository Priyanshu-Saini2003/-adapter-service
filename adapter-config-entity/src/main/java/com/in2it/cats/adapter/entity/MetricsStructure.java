package com.in2it.cats.adapter.entity;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetricsStructure {

	
	@Field("pipeline_id")
	private String pipelineId;
	@Field("metric_categories")
	private List<MetricCategoryStructure> metricCategories;
}
