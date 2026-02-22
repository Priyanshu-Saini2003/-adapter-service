package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "MASTER_CLASSIFICATION_CONDITION")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClassificationCondition {

	@Id
	private String id;
	
	@Field("condition_name")
	private String conditionName;
	
	@Field("key_name")
	private String keyName;
	
}
