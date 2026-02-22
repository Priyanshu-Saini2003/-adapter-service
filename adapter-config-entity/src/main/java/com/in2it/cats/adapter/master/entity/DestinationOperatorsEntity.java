package com.in2it.cats.adapter.master.entity;

import java.util.HashMap;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "MASTER_DESTINATION_OPERATORS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DestinationOperatorsEntity {

	@Id
	private String id;

	@Field("name")
	private String operatorName;

	private boolean status;

	private String icon;

	@Field(name = "default_node_properties")
	HashMap<String, Object> defaultNodeProperties;

	@Field(name = "custom_node_properties")
	HashMap<String, Object> customNodeProperties;
}
