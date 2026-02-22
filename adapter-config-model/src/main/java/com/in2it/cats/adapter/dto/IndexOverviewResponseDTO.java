package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class IndexOverviewResponseDTO {
	
	@JsonProperty("schema_name")
	private String schemaName;
	
	@JsonProperty("schema_type")
	private String schemaType;
	
	@JsonProperty("index_id")
	private String indexId;

}
