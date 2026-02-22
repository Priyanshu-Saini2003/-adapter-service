package com.in2it.cats.adapter.v2.dto;

import lombok.Data;

@Data
public class ClassificationResultDTO {
    private String nodeId;
    private String pipelineId;
    private String searchAfterKey;
    private boolean isClassified;
    private String classificationLevel;
    private String schemaName;
}
