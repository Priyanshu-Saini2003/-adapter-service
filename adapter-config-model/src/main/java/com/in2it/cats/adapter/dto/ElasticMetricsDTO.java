package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ElasticMetricsDTO {

    @JsonProperty("velocity")
    private String dataInFlowVelocity;
    @JsonProperty("average_latency")
    private String averageLatency;
}
