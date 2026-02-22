package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CustomIndexDataRequestDTO {
	
	@JsonProperty("index_name")
	private String indexName;
	@JsonProperty("pipeline_id")
	private String pipelineId;

	@JsonProperty("node_id")
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	private String nodeId;

	@JsonProperty("pre_node_id")
	private String previousNodeId;
	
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

	@JsonProperty("fetch_new_data")
	private boolean fetchNewData;

	@JsonProperty("search_after_key")
	private String searchAfterKey;
}
