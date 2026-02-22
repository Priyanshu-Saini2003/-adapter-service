package com.in2it.cats.adapter.v2.entity;

import java.util.List;

import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "classification_v2")
public class ClassificationV2Entity extends Node {
	
	@Id
	private String id;
	
	@Field("pipeline_id")
	private String pipeleineId;
	
	@Field("node_id")
	private String nodeId;
	
	@Field("previous_node_id")
	private String previousNodeId;
	
	@Field("selected_schema")
	private List<Schema> selectedSchemas;
	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class Schema {
		@Field("schema_name")
		private String schemaName;
		
		@Field("schema_id")
		private String schemaId;
		
		@Field("schema_info")
		private String schemaInfo;
		
		@Field("selected_event_classifications")
		private List<SelectedEventClassification> selectedEventClassification;
		
	}
	

}
