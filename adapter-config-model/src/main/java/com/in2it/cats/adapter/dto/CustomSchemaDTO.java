package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CustomSchemaDTO {

    @NotBlank(message = "Pipeline Id must not be blank")
    @NotNull(message = "Pipeline Id must not be null")
    @JsonProperty("pipeline_id")
    private String pipelineId;

    @NotBlank(message = "Node Id must not be blank")
    @NotNull(message = "Node Id must not be null")
    @JsonProperty("node_id")
    private String nodeId;

    @NotBlank(message = "Schema Id must not be blank")
    @NotNull(message = "Schema Id must not be null")
    @JsonProperty("schema_name")
    private String schemaName;

    @JsonProperty("is_active")
    private Boolean isActive;

    private String description;

    @JsonProperty("default_headers")
    private List<DefaultHeaders> defaultHeaders;

    @Data
    public static class DefaultHeaders {

        private String fields;

        @JsonProperty("data_type")
        private String dataType;

        private String description;

    }
}
