package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class DataAndHeaderSuggestionDTO {

	 @JsonProperty("index_name")
	    private String indexName;
	    @JsonProperty("header_name")
	    private String headerName;
	    @JsonProperty("search_key")
	    private String searchKey;
	    private int page;
	    @Schema(defaultValue = "10", description = "The size of the result set")
	    private int size=10;
}
