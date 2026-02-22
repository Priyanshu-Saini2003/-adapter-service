package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class GraphsSpecificDTO {

    @JsonProperty("data_lake_ids")
    private List<String> dataLakeIds;
    @JsonProperty("data_warehouse_ids")
    private List<String> dataWarehouseIds;
    @JsonProperty("date_lake_index_names")
    private List<String> dateLakeIndexNames;
    @JsonProperty("date_warehouse_index_names")
    private List<String> dateWarehouseIndexNames;
    @JsonProperty("search_key")
    private String key;
    @JsonProperty("start_time")
    private String startTime;
    @JsonProperty("end_time")
    private String endTime;

}
