package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DestinationOperatorsResponseDTO {


	private String id;
	@JsonProperty("operator_name")
	private String operatorName;
	private boolean status;
	private String icon;

}
