package com.in2it.cats.adapter.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MappingOfIndexDTO {

    @JsonProperty("connection_id")
    @NotNull(message="connectionId not present")
    @NotBlank(message = "connectionId can not be empty")
    private String connectionId;

    @JsonProperty("data_lake_id")
    @NotNull(message="dataLakeId not present")
    @NotBlank(message = "dataLakeId can not be empty")
    private String dataLakeId;

    @JsonProperty("data_lake_title")
    @NotNull(message="dataLakeTitle not present")
    @NotBlank(message = "dataLakeTitle can not be empty")
    private String dataLakeTitle;

    @JsonProperty("data_lake_type")
    private String dataLakeType;

    @JsonProperty("data_lake_encryption")
    private List<String> dataLakeEncryption;

    @JsonProperty("data_lake_category")
    private String dataLakeCategory;

    @JsonProperty("adapter_id")
    @NotNull(message="adapterId  not present")
    @NotBlank(message = "adapter id can not be empty")
    private String adapterId;

    @JsonProperty("retention_size")
    private double retentionSize=1;

    @JsonProperty("retention_days")
    private int retentionDays=1;

    @JsonProperty("is_archival_enable")
    private boolean isArchivalEnable=false;

    @JsonProperty("is_encryption_enable")
    private boolean isEncryptionEnable;

    @JsonProperty("encryption_type")
    private String encryptionType;

    @JsonProperty("mapping_index_with_topics")
    Map<String, IndexMappingDTO> mappingIndexWithTopics;

    
    @Data
    public static class IndexMappingDTO {
    	private List<TopicsInfo> topics;
    	private String chunkType;
    	private String logGroup;
    	private String separator;
    	private String fileLocation;

        @Data
        public static class TopicsInfo{
            private String topic;
            private String categorization;
        }
    	
    }

//    @Data
//    public static class TopicInfo
//    {
//        private String topic;
//        private String categorization;
//    }

}
