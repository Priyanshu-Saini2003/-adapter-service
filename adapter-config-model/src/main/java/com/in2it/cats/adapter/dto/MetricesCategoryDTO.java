package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class MetricesCategoryDTO {

    @JsonProperty("metric_category_name")
    private String metricCategoryName;

    @JsonProperty("metric_types")
    private List<MetricTypeDTO> metricTypes;

    @JsonProperty("is_custom")
    private boolean isCustom;

}
