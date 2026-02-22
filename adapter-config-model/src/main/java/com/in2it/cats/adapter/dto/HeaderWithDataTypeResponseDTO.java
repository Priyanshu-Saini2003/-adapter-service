package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class HeaderWithDataTypeResponseDTO {

	@JsonProperty("header_name")
	private String headerName;
	@JsonProperty("header_data_type")
	private String headerDataType;
}
