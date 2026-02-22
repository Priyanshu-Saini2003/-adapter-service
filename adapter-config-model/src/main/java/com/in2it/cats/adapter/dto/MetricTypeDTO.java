package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MetricTypeDTO {

    @JsonProperty("metric_type_name")
    private String metricTypeName;

    @JsonProperty("is_custom")
    private boolean isCustom;

}
