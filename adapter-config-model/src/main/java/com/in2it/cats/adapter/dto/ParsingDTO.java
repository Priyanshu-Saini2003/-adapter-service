package com.in2it.cats.adapter.dto;

import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class ParsingDTO {

    @JsonProperty("first_level_parsing")
    private List<FirstLevel> firstLevels;

    @NotBlank(message = "Node Id must not be blank")
    @NotNull(message = "Node Id must not be null")
    @JsonProperty("node_id")
    private String nodeId;

    @JsonProperty("previous_node_id")
    private String previousNodeId;

    @JsonProperty("pipeline_id")
    private String pipelineId;

    @JsonProperty("is_byol")
    private Boolean isByol = true;

    @JsonProperty("chunk_type")
    private String chunkType;

    private String oem;

    @JsonProperty("parsing_bucket")
    private List<ParsingBucket> parsingBuckets;

    @Data
    public static class FirstLevel {

        @JsonProperty("first_level_id")
        private String firstLevelId;

        @JsonProperty("parser_type_id")
        private String parserTypeId;

        @JsonProperty("parser")
        private String parser;

        @JsonProperty("header_list")
        private Set<Header> headerLists;

        @JsonProperty("selected_header")
        private String selectedHeader;

    }

    @Data
    public static class ParsingBucket {

        @JsonProperty("first_level_id")
        private String firstLevelId;

        @JsonProperty("second_level_id")
        private String secondLevelId;

        @JsonProperty("parsed_bucket")
        private String parsedBucket;

        @JsonProperty("bucket_count")
        private Integer bucketCount;

        @JsonProperty("custom_parser_name")
        private String customParserName;

        @JsonProperty(value = "is_bucked_parsed",required = false,defaultValue = "false")
        private boolean parsedApplied;

        @JsonProperty("parsed_type")
        private String parsedType;

        @JsonProperty("parsing_logic_type")
        private String parsingLogicType;

        @JsonProperty("parsing_headers")
        private String parsingHeaders;

        @JsonProperty("parsing_logic")
        private String parsingLogic;

        @JsonProperty("selected_logic")
        private String selectedLogic;

        @JsonProperty("selected_bucket_headers")
        private Set<Header> selectedBucketHeaders;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Header{

        @JsonProperty("fieldName")
        private String fieldName;

        @JsonProperty("headerName")
        private String headerName;
        
        @JsonProperty("active")
        private boolean isActive;

        @JsonProperty("dataType")
        private String dataType;
        
        
    }

}
