package com.in2it.cats.adapter.entity;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class HeaderList {

	@Field("column_name")
	private String columnName;
	@Field("data_type")
	private String dataType;
	@Field("is_active")
	private boolean isActive;
	@Field("column_description")
	private String columnDescription;
	@Field("encrypted")
	private boolean encrypted;
	@Field("masked")
	private boolean masked;
}
