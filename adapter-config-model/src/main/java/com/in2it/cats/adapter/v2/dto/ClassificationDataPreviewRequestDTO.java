package com.in2it.cats.adapter.v2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassificationDataPreviewRequestDTO {

    @NotNull(message = "Pipeline Id must not be null")
    @NotBlank(message = "Pipeline Id must not be empty or blank")
    @JsonProperty("pipeline_id")
    private String pipelineId;

    @NotNull(message = "Previous node Id must not be null")
    @NotBlank(message = "Previous node Id must not be empty or blank")
    @JsonProperty("previous_node_id")
    private String previousNodeId;

    @NotNull(message = "Schema name must not be null")
    @NotBlank(message = "Schema name must not be empty or blank")
    @JsonProperty("schema_name")
    private String schemaName;

    @JsonProperty("search_after_key")
    private String searchAfterKey;
}

