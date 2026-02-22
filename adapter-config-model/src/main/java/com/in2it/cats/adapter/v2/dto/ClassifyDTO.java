package com.in2it.cats.adapter.v2.dto;

import java.util.List;

import lombok.Data;

@Data
public class ClassifyDTO {
    private String nodeId;
    private String pipelineId;
    private String previousNodeId;
    private List<SchemaEventClassificationDTO> schemaEventClassificationDTOList;

    @Data
    public static class SchemaEventClassificationDTO {
        private String schemaName;
        private List<String> eventClassificationIds;
    }
}
