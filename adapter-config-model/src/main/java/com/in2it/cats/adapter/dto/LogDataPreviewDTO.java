package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LogDataPreviewDTO {
	
	@JsonProperty("bucket_name")
	private String bucketName;
	
	@JsonProperty("parser_value")
	private String parserValue;
	
	@JsonProperty("node_id")
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	private String nodeId;
	
	@JsonProperty("is_data_preview")
	private boolean isDataPreview;
	
	private int page;
	
	private int size;

	@JsonProperty("search_after_key")
	private String searchAfterKey;

}
