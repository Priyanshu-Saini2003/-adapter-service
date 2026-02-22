package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataLakeCategoryDTO {
	private String id;
    private String title;
    private DataLakeTypeDTO dataLakeType;
    private String[] encryption;
    private String category;
    @JsonProperty("index")
    private String indices;
    @JsonProperty("utilisedSpace")
    private String spaceUsed;
    // here we add new key for data lake details
    private String status;
    private String icon;
    private String retention;
    private List<String> dataCategories;
    private String compliance;
    private String timeAgo;
}