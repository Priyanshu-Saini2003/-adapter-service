package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SelectHeadersDTO {

	@JsonProperty("page_number")
	@Schema(name = "Page Number",example = "0")
	private int pageNumber=0;
	@JsonProperty("page_size")
	@Schema(name = "Page Size",example = "10")
	private int pageSize=10;
	@JsonProperty("schema_name")
	@Schema(description = "Name of schema",example="security_incident" )
	private String schemaName;
	@JsonProperty("request_field_type")
	@Schema(description = "Request field type",example = "Custom Field")
	private String requestFieldType;
	@JsonProperty("search_key")
	@Schema(description = "Name of search header",example = "da")
	private String searchKey;
	@JsonProperty("pipeline_id")
    @Schema(description = "Pipeline Id",example = "PIP_0076")
	private String pipelineId;
	@JsonProperty("node_id")
	@Schema(description = "Node Id",example = "e98a9b33-78a2-4c55-b2de-1898c2576fc3")
	private String nodeId;
}
