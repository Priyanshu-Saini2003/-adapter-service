package com.in2it.cats.adapter.entity;


import java.util.List;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class MetricCategoryStructure {

	@Field("metric_category_name")
    private String metricCategoryName;

	@Field("metric_types")
    private List<String> metricTypes;
}
