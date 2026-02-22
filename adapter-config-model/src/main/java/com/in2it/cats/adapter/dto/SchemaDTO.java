package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class SchemaDTO {
	
	@JsonProperty("schema_name")
	private String schemaName;
	
	@JsonProperty("schema_description")
	private String schemaDesc;
	
	@JsonProperty("matching_percentage")
	private int matchingPer;
	
	@JsonProperty("mapper_count")
	private int mapperCount;

}
