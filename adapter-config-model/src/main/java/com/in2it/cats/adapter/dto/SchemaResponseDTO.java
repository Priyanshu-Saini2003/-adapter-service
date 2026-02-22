package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SchemaResponseDTO {

    @JsonProperty("schema_name")
    private String schemaName;

    @JsonProperty("size")
    private int size;

    @JsonProperty("search_after")
    private String searchAfter;
}
