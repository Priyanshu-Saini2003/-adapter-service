package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GlobalSchemaNameDTO {

    @JsonProperty("schema_name")
    private String schemaName;

    @JsonProperty("index_name")
    private String indexName;

    @JsonProperty("doc_count")
    private String documentCount;
}

