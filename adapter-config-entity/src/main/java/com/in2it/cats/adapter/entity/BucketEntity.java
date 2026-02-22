package com.in2it.cats.adapter.entity;

import java.util.List;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection ="buckets" )
public class BucketEntity{

	@Id
	private String id;

	@Field("pipeline_id")
	private String pipelineId;

	@Field("node_id")
	private String nodeId;

	@Field("index_name")
	private String indexName;

	@Field("connection_id")
	private String connectionId;

	@Field("parse_index_name")
	private String parseIndexName;

	@Field("groks")
	private List<Grok> groks;

	@Field("bucket_details")
	private List<Bucket> bucketDetails;



	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Bucket{

		@Field("bucket_id")
		@JsonIgnore
		private String bucketId=generateRandomId();

		@Field("bucket_name")
		@JsonProperty("bucket_name")
		private String bucketName;

		@Field("bucket_logs")
		@JsonProperty("bucket_logs")
		private List<String> bucketLogs;

		@Field("unparsed_log_id")
		private List<String> unparsedBucketLog;


		private String generateRandomId() {
			return UUID.randomUUID().toString();
		}
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Grok{
		@Field("grok_id")
		private String grokId;
		@Field("grok_pattern")
		private String grokPattern;
		@Field("bucket_id")
		private String bucketId;

	}
}
