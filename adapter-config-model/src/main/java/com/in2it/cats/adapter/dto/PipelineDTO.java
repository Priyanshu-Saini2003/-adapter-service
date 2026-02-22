package com.in2it.cats.adapter.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PipelineDTO {


    @JsonProperty("pipeline_id")
    private String pipelineId;

    @NotBlank(message = "pipeline_name must not be blank")
    @NotNull(message = "pipeline_name must not be null")
    @JsonProperty("pipeline_name")
    private String pipelineName;

    @NotBlank(message = "connection_id must not be blank")
    @NotNull(message = "connection_id must not be null")
    @JsonProperty("connection_id")
    private String connectionId;
    
    private String standard;
    
    private String stage;
    
    @JsonProperty("group_id")
    private String groupId;
    
    @JsonProperty("nodes")
    private List<Map<String, Object>> nodes;

    @JsonProperty("links")
    private List<Map<String, Object>> links;

    @JsonProperty("reference_id")
    private String referenceId;

    private String version;

    @JsonProperty("updated_by")
    private String updatedBy;

}
