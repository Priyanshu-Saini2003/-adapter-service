package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Valid
public class DataMapperDTO {

    private String id;

    @JsonProperty("pipeline_id")
    @NotBlank(message = "Pipeline Id must not be blank ")
    @NotNull(message = "Pipeline Id must not be null")
    private String pipelineId;

    @JsonProperty("node_id")
    @NotBlank(message = "Node Id must not be blank ")
    @NotNull(message = "Node Id must not be null")
    private String nodeId;

    @JsonProperty("previous_node_id")
    @NotBlank(message = "Previous Node Id must not be blank ")
    @NotNull(message = "Previous Node Id must not be null")
    private String previousNodeId;

    private List<SchemaInfoDTO> schemas;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SchemaInfoDTO
    {
        private String schemaName;
        private String mapperName;
        private String description;
        private boolean isCustom;
        private boolean autoComplete;
        private List<HeaderInfoDTO> dataMappingInfo;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HeaderInfoDTO
    {
    private List<SourceHeaderDTO> sourceHeaders;
    private List<DestinationHeaderDTO> destinationHeaders;
    private DataTransformationDTO dataTransformation;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SourceHeaderDTO
    {
        private String id;
        private String sourceName;
        private String sourceDataType;
        private String sourceData;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DestinationHeaderDTO
    {
        private String id;
        private String destinationName;
        private String destinationDataType;
        private boolean isDestinationCustom;
        private String description;
        private String destinationData;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataTransformationDTO {
        private String scriptKey;
        private TransformationOperation transformationOperation;

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransformationOperation {
        private String operationType;
        private SplitOperation splitOperation;
        private MergeOperation mergeOperation;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SplitOperation {
        private String delimeter;
        private int splitIndex;
        private List<SplitFieldMapping> fieldsMapping;

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MergeOperation {
        private String delimeter;

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SplitFieldMapping {
        private int part;
        private String splitValue;
        private String mapTo;

    }
}
