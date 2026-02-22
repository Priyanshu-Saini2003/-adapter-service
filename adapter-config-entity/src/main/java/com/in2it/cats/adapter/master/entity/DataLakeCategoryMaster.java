package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@Document(collection = "MASTER_DATA_LAKE")
public class DataLakeCategoryMaster {
    @Id
    private String id;
    @JsonProperty("dataLakeType")
    private String type;
    private String icon;
    private String category;
    private String title;
    private String[] encryption;
}