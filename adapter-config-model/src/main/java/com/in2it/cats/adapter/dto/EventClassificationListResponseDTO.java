package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventClassificationListResponseDTO {
	
	private String id;
	
	@JsonProperty("event_classification_id")
	private String eventClassificationId;
	
	@JsonProperty("event_classification_name")
	private String eventClassificationName;
	
	private String origin;
	
	private Status status;
	
	private String schema;

	@JsonProperty("event_type")
	private List<String> eventType;

	@JsonProperty("created_by")
	private String createdBy;
	
	@JsonProperty("created_on")
	private String createdOn;
	
	private boolean trigger;

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Status{
		private String name;
		private String icon;
	}
	
}
