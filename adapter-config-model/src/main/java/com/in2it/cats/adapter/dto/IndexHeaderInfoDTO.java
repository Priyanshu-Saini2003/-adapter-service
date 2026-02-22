package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class IndexHeaderInfoDTO {

    private String fieldName;
    private String headerName;
    @JsonProperty("active")
    private boolean isActive;
    private String dataType;
}