package com.in2it.cats.adapter.master.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.in2it.cats.adapter.entity.HeaderList;
import com.in2it.cats.adapter.entity.MappingList;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Document(collection = "MASTER_SCHEMA_DETAILS")
public class SchemaDetailsMaster {
	
	@Id
	private String id;
	@Field("schema_name")
	private String schemaName;
	@Field("schema_description")
	private String schemaDescription;
	@Field("schema_category")
	private String schemaCategory;
	@Field("header_list")
	private List<HeaderList> headerList;
	@Field("mapping_list")
	private List<MappingList> mappingList;
}
