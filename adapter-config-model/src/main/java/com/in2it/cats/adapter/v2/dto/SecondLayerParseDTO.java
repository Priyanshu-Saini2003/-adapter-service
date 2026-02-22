package com.in2it.cats.adapter.v2.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SecondLayerParseDTO {

    @NotBlank(message = "Node Id must not be blank ")
    @NotNull(message = "Node Id must not be null")
    private String nodeId;

    @NotBlank(message = "Pipeline Id must not be blank ")
    @NotNull(message = "Pipeline Id must not be null")
    private String pipelineId;

    private List<BucketHeaderInfo> bucketHeaderInfoList;

    private String parserValue;
    private String logicHeader;
    private String parsingLogic;
    private String logicType;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BucketHeaderInfo {
        private String headerName;
        private List<String> buckets;
    }
}
