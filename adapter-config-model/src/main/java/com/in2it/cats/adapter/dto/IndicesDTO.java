package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public  class IndicesDTO {
    @JsonProperty("index_name")
    private String indexName;
    @JsonProperty("schema_name")
    private String schemaName;
    @JsonProperty("is_custom")
    private boolean isCustom;
    @JsonProperty("is_process_data_insert")
    private boolean isProcessDataInsert;
}
