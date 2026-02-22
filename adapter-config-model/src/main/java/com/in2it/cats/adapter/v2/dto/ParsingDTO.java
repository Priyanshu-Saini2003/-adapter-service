package com.in2it.cats.adapter.v2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParsingDTO {

    private String id;
    private String nodeId;
    private String pipelineId;
    private String previousNodeId;
    private String sourceIndexName;
    private boolean parsingMethod;
    private String searchQuery;
    private String chunkType;
    private String oem;
    private ParserDTO parser;
    private List<SelectedBucketDTO> selectedBuckets;
    private List<LogicInfoDTO> logicInfoList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParserDTO {
        private String id;
        private String name;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LogicInfoDTO {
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

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectedBucketDTO {
        private String moduleId;
        private String moduleName;
        private List<BucketsDTO> bucketList;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class BucketsDTO {
            private String name;
            private String id;
            private String count;
        }
    }
}

