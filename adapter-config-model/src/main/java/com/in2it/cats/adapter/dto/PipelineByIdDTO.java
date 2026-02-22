package com.in2it.cats.adapter.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PipelineByIdDTO {
    
    private String id;

    @JsonProperty("pipeline_id")
    private String pipelineId;

    @JsonProperty("pipeline_name")
    private String pipelineName;

    @JsonProperty("nodes")
    private List<Map<String, Object>> nodes;
    
    @JsonProperty("links")
    private List<Map<String, Object>> links;

    private PipelineStatusDTO status;

    @JsonProperty("created_date")
    private String createdDate;

    @JsonProperty("updated_date")
    private String updatedDate;

    private String owners;

    private String collaborators;
    
}
