package com.in2it.cats.adapter.v2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlertClearLogicDTO {
    @JsonProperty("selected_builder_mode")
    private String selectedBuilderMode;

    @JsonProperty("query")
    private String query;

}
