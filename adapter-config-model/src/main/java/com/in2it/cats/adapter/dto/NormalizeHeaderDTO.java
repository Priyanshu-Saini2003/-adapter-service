package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NormalizeHeaderDTO {

	@JsonIgnore
	private String id;

	@JsonProperty("previous_node_id")
	@NotBlank(message = "Previous Node Id must not be blank ")
	@NotNull(message = "previous Node Id must not be null")
	private String previousNodeId;
	
	@JsonProperty("node_id")
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	private String nodeId;
	
	@JsonProperty("pipeline_id")
	@NotBlank(message = "Pipeline Id must not be blank ")
	@NotNull(message = "Pipeline Id must not be null")
	private String pipelineId;
	
	@JsonIgnore
	private String indexName;

	
	@JsonProperty("normalization_setting")
	private List<NormalizationSetting> normalizationSetting;
	
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class NormalizationSetting{
		
		@JsonProperty("header_name")
		private String headerName;
		
		@JsonProperty("maped_header_name")
		private String mapedHeaderName;
		
		@JsonProperty("data_type")
		private String dataType;
		
		@JsonProperty("data_value")
		private String dataValue;
		
		@JsonProperty("decimal_place")
		private String decimalPlace;

		@JsonProperty("use_thousand_separator")
		private boolean thousandSeparator=false;
		
		@JsonProperty("local")
		private String localValue;
		
		@JsonProperty("normalization_logic_type")
		private String normalizationLogicType;
		
		@JsonProperty("lookup_setting")
		private List<LookupSetting> lookupSetting;
	}
	
	
	
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class LookupSetting {

		@JsonProperty("default_value")
		private String defaultValue;
		
		@JsonProperty("lookup_value")
		private String lookupValue;

	}
}
