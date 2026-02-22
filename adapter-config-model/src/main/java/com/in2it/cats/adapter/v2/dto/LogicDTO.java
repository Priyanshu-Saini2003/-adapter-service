package com.in2it.cats.adapter.v2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogicDTO {

    private String nodeId;
    private String pipelineId;
    private List<LogicBucketDTO> buckets;
    private HeaderDTO header;
    private LogicTypeDTO logicType;
    private String logicName;
    private String parsingLogic;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LogicBucketDTO {
        private String bucketName;
        private String moduleName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HeaderDTO {
        private String id;
        private String headerName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LogicTypeDTO {
        private String id;
        private String name;
    }
}
