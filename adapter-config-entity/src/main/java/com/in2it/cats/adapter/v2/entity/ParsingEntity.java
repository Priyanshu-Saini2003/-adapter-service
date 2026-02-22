package com.in2it.cats.adapter.v2.entity;

import java.util.List;

import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode (callSuper = false)
@Document(collection = "bucket_parsing")
public class ParsingEntity extends Node{
    @Id
    private String id;
    private String nodeId;
    private String pipelineId;
    private String previousNodeId;
    public boolean parsingMethod;
    public String sourceIndexName;
    public String searchQuery;
    public String chunkType;
    public String oem;
    public Parser parser;
    public List<SelectedBucket> selectedBuckets;
    private List<LogicInfo> logicInfoList;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Parser{
        public String id;
        public String name;
        public String grokPattern;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LogicInfo {
        private List<LogicBucket> buckets;
        private Header header;
        private LogicType logicType;
        private String logicName;
        private String parsingLogic;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class LogicBucket{
            public String bucketName;
            public String moduleName;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Header{
            public String id;
            public String headerName;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class LogicType{
            public String id;
            public String name;
        }

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectedBucket{
        public String moduleId;
        public String moduleName;
        public List<Bucket> bucketList;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Bucket{
            public String name;
            public String id;
            public String count;
        }
    }



}














