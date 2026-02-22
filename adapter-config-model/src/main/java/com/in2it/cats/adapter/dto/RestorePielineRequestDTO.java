package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestorePielineRequestDTO {
	
	@NotBlank(message =  "source pipeline id can not be null or blank")
    @JsonProperty("source_pipeline_id")
	private String sourcePipelineId;
	
	@NotBlank(message =  "target pipeline id can not be null or blank")
    @JsonProperty("target_pipeline_id")
	private String targetPipelineId;

}
