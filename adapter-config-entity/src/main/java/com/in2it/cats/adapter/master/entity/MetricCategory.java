package com.in2it.cats.adapter.master.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Document(collection = "MASTER_CLASSIFICATION_METRIC")
public class MetricCategory {

    @Id
    private String id;
    @Field("metric_category")
    @JsonProperty("metric_category")
    private String metricCategory;
    @Field("metric_types")
    @JsonProperty("metric_types")
    private List<MetricType> metricTypes;
    private boolean isCustom;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class MetricType {
        @Field("type")
        @JsonProperty("metric_type")
        private String metricType;
        private boolean isCustom;

    }

}
