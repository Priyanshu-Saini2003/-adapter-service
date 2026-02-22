package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataWarehouseDTO {
    private String id;
    private String title;
    @JsonProperty("connection_type")
    private DataLakeTypeDTO dataLakeType;
    private String category;
    private WarehouseIndex index;
    @JsonProperty("utilised_space")
    private String spaceUsed;
    @JsonProperty("data_categories")
    private List<String> dataCategories;
    private List<String> compliance;
    private List<String> encryption;
    private ConnectionListDTO.Status status;
    @JsonProperty("last_ingestion_time")
    private String lastIngestionTime;

    @Data
    public class WarehouseIndex {
        @JsonProperty("index_set_count")
        private long indexSetCount;
        @JsonProperty("secondary_index_count")
        private long secondaryIndexCount;
        @JsonProperty("total_index_count")
        private long totalIndexCount;
    }
}
