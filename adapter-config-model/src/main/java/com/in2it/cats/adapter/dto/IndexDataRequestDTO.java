package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IndexDataRequestDTO {

	@JsonProperty("search_name")
	private String searchName;
	
	@NotNull
	@JsonProperty("index_name")
	private String indexName;
	
	@NotNull
	@JsonProperty("start_time")
	private long startTime;
	
	@NotNull
	@JsonProperty("end_time")
	private long endTime;
	
	@JsonProperty("page")
	private int page;
	
	@JsonProperty("size")
	private int size;

	@JsonProperty("parse_type")
    private boolean parseType;

	@JsonProperty("search_after_key")
	private String searchAfterKey;
}

