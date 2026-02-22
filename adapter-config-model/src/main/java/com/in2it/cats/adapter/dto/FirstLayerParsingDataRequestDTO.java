package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FirstLayerParsingDataRequestDTO {
	@JsonProperty("node_id")
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	private String nodeId;
	@JsonProperty("parser_value")
	private String parserValue;
	private int size;
	private int page;
	
	@JsonProperty("start_time")
	private long startTime;
	
	@JsonProperty("end_time")
	private long endTime;

	@JsonProperty("search_after_key")
	private String searchAfterKey;
}
