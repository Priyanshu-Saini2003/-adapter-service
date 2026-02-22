package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BucketResponse {

	@JsonIgnore
	private String id;
	
	@JsonProperty("pipeline_id")
	private String pipelineId;
	
	@JsonProperty("node_id")
	private String nodeId; 
	
	@JsonProperty("index_name")
	private String indexName;
	
	@JsonProperty("connection_id")
	private String connectionId;
	
	@JsonProperty("bucket_details")
	private List<Bucket> bucketDetails;
	
	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Bucket{
		
		@JsonProperty("bucket_id")
		private String bucketId;
		
		@JsonProperty("bucket_name")
		private String bucketName;
		
		@JsonIgnore
		private List<String> bucketLogs;

	}
	
}
