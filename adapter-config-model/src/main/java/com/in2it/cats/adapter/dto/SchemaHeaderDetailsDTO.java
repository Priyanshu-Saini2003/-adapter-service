package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SchemaHeaderDetailsDTO {
	
	@JsonProperty("column_name")
	private String columnName;
	
	@JsonProperty("data_type")
	private String dataType;
	
	@JsonProperty("is_active")
	private boolean isActive;

	@JsonProperty("column_description")
	private String columnDescription;

	@JsonProperty("encrypted")
	private boolean encrypted;

	@JsonProperty("masked")
	private  boolean masked;


}
