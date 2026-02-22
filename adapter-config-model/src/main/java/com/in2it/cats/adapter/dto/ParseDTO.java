package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ParseDTO {

    @JsonProperty("node_id")
    @NotNull
    private String nodeId;

    @JsonProperty("grok_id")
    @NotNull
    private String grokId;
    
    private String query;

    @JsonProperty("is_system_parser")
    boolean isSystemParser;

    @JsonProperty("is_search_parser")
    boolean isSearchParser;

}
