package com.in2it.cats.adapter.dto;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BucketDTO {

	
	@JsonIgnore
	private String id;
	
	@JsonProperty("pipline_id")
	@NotBlank(message = "Pipeline Id must not be blank ")
	@NotNull(message = "Pipeline Id must not be null")
	private String pipelineId;
	
	@JsonProperty("node_id")
	@NotBlank(message = "Node Id must not be blank ")
	@NotNull(message = "Node Id must not be null")
	private String nodeId;

	@JsonProperty("previous_node_id")
	private String previousNodeId;
	
	@JsonProperty("index_name")
	private String indexName; 
	
	@JsonProperty("connection_id")
	private String connectionId;
	
	@JsonProperty("bucket_details")
	private List<Bucket> bucketDetails;
	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class Bucket{


		@JsonIgnore
		private String bucketId=generateRandomId();

		@JsonProperty("bucket_name")
		private String bucketName;

		@JsonProperty("bucket_logs")
		private List<String> bucketLogs;

		private List<String> unparsedBucketLog;


		private String generateRandomId() {
			return UUID.randomUUID().toString();
		}
	}

	

}
