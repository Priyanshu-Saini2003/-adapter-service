package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class IndexHeaderDTO {

    @JsonProperty("index_name")
    private String indexName;

    @JsonProperty("header_list")
    private List<IndexHeaderInfoDTO> headerList;
}