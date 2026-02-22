package com.in2it.cats.adapter.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ParsingOverviewDTO {
	@JsonProperty("chunk_type")
	private String chunk_type;
	
	@JsonProperty("oem")
	private String oem;
	
	@JsonProperty("bucket_details")
	private List<BucketDetails> bucket_details;
	
	@Data
	public static class BucketDetails{
		@JsonProperty("bucket")
		private String bucket;
		
		@JsonProperty("basic_parsing_details")
		private Map<String, Object> basicParsingDetails;
		
		@JsonProperty("second_level_parsing_details")
		private Map<String, Object> secondLevelParsingDetails;
	}
	
}
