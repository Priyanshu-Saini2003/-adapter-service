package com.in2it.cats.adapter.dto;

import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParsingDataPreviewDTO {
	
	private List<ParseBucket> buckets;
	
	@JsonProperty("parser_value")
	private String parserValue;
	
	@JsonProperty("node_id")
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	private String nodeId;
	
	@JsonProperty("is_data_preview")
	private boolean isDataPreview;
	
	
	@JsonProperty("search_after_key")
	private String searchAfterKey;
	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class ParseBucket{
		
		@JsonProperty("bucket_header")
		private String bucketHeader;
		
		@JsonProperty("bucket_values")
		private Set<String> bucketValues;
	}

}
