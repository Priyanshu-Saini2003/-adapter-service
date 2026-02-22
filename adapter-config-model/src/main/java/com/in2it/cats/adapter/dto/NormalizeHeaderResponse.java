package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NormalizeHeaderResponse {
	
	private String id;
	
	@JsonProperty("header_name")
	private String headerName;
	
	@JsonProperty("maped_header_name")
	private String mapedHeaderName;
	
	@JsonProperty("data_type")
	private String dataType;
	
	@JsonProperty("data_value")
	private String dataValue;
	
	@JsonProperty("node_id")
	private String nodeId;
	
	@JsonProperty("pipeline_id")
	private String pipelineId;
	
	@JsonProperty("index_name")
	private String indexName;
	
	@JsonProperty("lookup_setting")
	private List<LookupSetting> lookupSetting;
	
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
