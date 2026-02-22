package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;


@Data
public class ProtocolConfigurationDTO {
	
	private String id;
	@JsonProperty("field_name")
	private String fieldName;
	private String description;
	@JsonProperty("data_type")
	private String dataType;
	private String validation;
	@JsonProperty("is_modifiable")
	private boolean isModifiable;
	@JsonProperty("is_hidden")
	private boolean isHidden;
	@JsonProperty("is_mandatory")
	private boolean isMandatory;


}
