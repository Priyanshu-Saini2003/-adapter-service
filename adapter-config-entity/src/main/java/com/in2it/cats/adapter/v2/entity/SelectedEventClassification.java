package com.in2it.cats.adapter.v2.entity;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class SelectedEventClassification {
	
	@Field("id")
	private String id;
	
	@Field("event_classification_id")
	private String eventClassificationId;
	
	@Field("event_classification_name")
	private String eventClassificationName;
	
	private String origin;
	
	private Status status;
	
	private String schema;
	
	@Field("event_type")
	private List<String> eventType;
	
	@Field("created_by")
	private String createdBy;
	
	@Field("created_on")
	private String createdOn;
	
	private boolean trigger;
	
	private String rowId;
	
	@Field("isSelected")
	private boolean isSelected;
	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Status{
		private String name;
		private String icon;
	}

}
