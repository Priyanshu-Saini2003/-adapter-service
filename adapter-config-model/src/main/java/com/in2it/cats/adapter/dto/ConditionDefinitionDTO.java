package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConditionDefinitionDTO {

	@JsonProperty("builder_mode")
	private String builderMode;
	private ElasticSearchResponseDTO conditions;
//	for ui support
	@JsonProperty("conditions_for_preview")
	private Object conditionsForPreview;
}
