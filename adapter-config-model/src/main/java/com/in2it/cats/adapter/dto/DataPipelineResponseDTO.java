package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataPipelineResponseDTO {
	
	@JsonProperty("pipeline_id")
	private String pipelineId;
	@JsonProperty("pipeline_name")
	private String pipelineName;
	@JsonProperty("status")
	private Status status;
	@JsonProperty("created_date")
	private String createdDate;
	@JsonProperty("updated_date")
	private String updatedDate;
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Status
	{
		private String status_name;
		private String icon;
	}
}
