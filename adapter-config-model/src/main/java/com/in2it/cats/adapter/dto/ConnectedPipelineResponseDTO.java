package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConnectedPipelineResponseDTO {
	
    @JsonProperty("pipeline_id")
    private String pipelineId;
    @JsonProperty("pipeline_name")
    private String pipelineName;
    private String owner;
    private String collaborators;
    private PipelineStatusDTO status;
    @JsonProperty("version")
    private String versionAndStage;

}
