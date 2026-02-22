package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SelectHeadersResponseDTO {

	private Object headerList;
	private int count;
	@JsonProperty("custom_fields_count")
	private int customFieldsCount;
	@JsonProperty("mapped_fields_count")
	private int mappedFieldsCount;
}
