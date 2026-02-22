package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NormalizationDataResponseDTO {

	@JsonProperty("header_name")
	private String headerName;
	@JsonProperty("data_type")
	private String dataType;
	@JsonProperty("mapped_header_name")
	private String mappedHeaderName;
	@JsonProperty("lookup_setting")
	private List<NormalizeHeaderDTO.LookupSetting> lookupSetting;
}
