package com.in2it.cats.adapter.master.entity;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Document(collection = "MASTER_BUILDER_MODE")
@Data
public class BuilderModeEntity {
	
	private String id;
	
	@Field("name")
	private String name;
}
