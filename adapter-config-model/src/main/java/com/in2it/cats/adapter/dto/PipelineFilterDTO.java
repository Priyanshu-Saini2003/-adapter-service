package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PipelineFilterDTO {

    @JsonProperty("Pipeline Id")
    private String pipelineId;
    @JsonProperty("Pipeline name")
    private String pipelineName;
    @JsonProperty("Owners")
    private String owners;
    @JsonProperty("Collaborators")
    private String collaborators;
    @JsonProperty("Status")
    private String status;
    @JsonProperty("Date Created")
    private String createdDate;
    @JsonProperty("Last Updated")
    private String updatedDate;
}
