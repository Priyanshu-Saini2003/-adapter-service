package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SimplifiedDataDTO {
    private int count;
    private List<SimplifiedRowDTO> rows;
    
    @JsonProperty("search_after_key")
    private String searchAfterKey;
}
