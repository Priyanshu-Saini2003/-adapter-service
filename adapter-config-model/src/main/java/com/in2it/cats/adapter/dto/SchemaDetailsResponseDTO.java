package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.in2it.cats.adapter.dto.ConnectionListDTO.Status;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SchemaDetailsResponseDTO {
	
	private String title;
	@JsonProperty("avg_latency")
	private String avgLatency;
	private String velocity;
	@JsonProperty("used_storage")
	private String usedStorage;
	@JsonProperty("retention_policy")
	private String retentionPolicy;
	private String compliance;
	private Status status;

}
