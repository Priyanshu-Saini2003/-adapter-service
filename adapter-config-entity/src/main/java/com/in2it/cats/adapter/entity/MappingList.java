package com.in2it.cats.adapter.entity;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class MappingList {
	
	@Field("mapper_name")
	private String mapperName;
	
	@Field("header_mapping_list")
	private List<HeaderMappingList> headerMappingList;
	

}
