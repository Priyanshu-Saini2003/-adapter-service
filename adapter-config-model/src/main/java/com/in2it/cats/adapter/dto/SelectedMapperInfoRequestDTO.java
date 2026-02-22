package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor 
@AllArgsConstructor
public class SelectedMapperInfoRequestDTO {
	@JsonProperty("schema_name")
	private String schemaName;
	@JsonProperty("mapper_name")
	private String mapperName;
}
