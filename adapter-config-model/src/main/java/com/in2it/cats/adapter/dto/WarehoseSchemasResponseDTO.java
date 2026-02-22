package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WarehoseSchemasResponseDTO {
	
	private String schemaName;
	private int indexes;
	private String storage;
	private String compliance;
	private String lastUpdated;
	private String owner;


}
