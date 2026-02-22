package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataSourceDTO {

    private String id;

    @JsonProperty("connection_id")
    private String connectionId;

    @JsonProperty("connection_name")
    private String connectionName;

    @JsonProperty("connection_type")
    private String connectionType;

    @JsonProperty("data_lake_title")
    private String dataLakeTitle;

    @JsonProperty("data_lake_type")
    private String dataLakeType;

    @JsonProperty("connection_type_image")
    private String connectionTypeImage;

    @JsonProperty("data_lake_type_image")
    private String dataLakeTypeImage;

}
