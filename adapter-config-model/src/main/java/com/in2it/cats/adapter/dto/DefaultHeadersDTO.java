package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DefaultHeadersDTO {
	@JsonProperty("column_name")
	private String fields;
	@JsonProperty("data_type")
	private String dataType;
	@JsonProperty("column_description")
	private String description;

}
