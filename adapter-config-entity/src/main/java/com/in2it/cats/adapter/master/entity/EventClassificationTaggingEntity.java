package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;
@Data
@Document(collection = "MASTER_EVENT_CLASSIFICATION_TAGGING")
public class EventClassificationTaggingEntity {

	
	@Id
	private String id;
	@Field("event_category")
	private String eventCategory;
	@Field("associated_subcategory")
	private String associatedSubcategory;
	@Field("low_level_Category")
	private String lowLevelCategory;
	@Field("event_type")
	private String eventType;
}
