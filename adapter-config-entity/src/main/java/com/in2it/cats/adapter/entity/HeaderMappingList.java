package com.in2it.cats.adapter.entity;

import java.util.Map;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class HeaderMappingList {

	@Field("source_column_name")
	private String sourceColumnName;
	@Field("destination_column_name")
	private String destinationColumnName;
	
	
	@Field("transformation_type")
	private String transformationType;
	
	@Field("lookup_data")
	private Map<String, Map<String, String>> lookupData;
	
	@Field("script")
	private String script;

	private String description;
}
