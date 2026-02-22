package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PipelineResponseDTO {

    private String id;
    @JsonProperty("pipeline_id")
    private String pipelineId;
    @JsonProperty("pipeline_name")
    private String pipelineName;
    private String owners;
    private String collaborators;
    private PipelineStatusDTO status;
    @JsonProperty("created_date")
    private String createdDate;
    @JsonProperty("updated_date")
    private String updatedDate;
    @JsonProperty("version")
    private String versionAndStage;
    @JsonProperty("group_id")
    private String groupId;

    @JsonProperty("connection_id")
    private String connectionId;
    @JsonProperty("is_affected")
    private boolean isAffected;
    
}
