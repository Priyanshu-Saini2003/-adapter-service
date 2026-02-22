package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataClassificationHeaderDataDTO {
    @JsonProperty("headerName")
    private String headerName;
    @JsonProperty("dataType")
    private String headerDataType;
    
    
    // Below fields are created for only UI-Suport
    private String fieldName;
    private Boolean active;
    private Boolean isSelected;
    
}
