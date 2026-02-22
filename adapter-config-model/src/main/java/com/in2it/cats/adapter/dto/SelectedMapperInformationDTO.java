package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SelectedMapperInformationDTO {
	@JsonProperty("mapped_field")
	private String mappedField;
	@JsonProperty("schema_header")
	private String schemaHeader;
	private String description;
}
