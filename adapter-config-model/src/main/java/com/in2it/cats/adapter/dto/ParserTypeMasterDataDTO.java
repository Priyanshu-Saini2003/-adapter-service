package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParserTypeMasterDataDTO {
	
	private String id;
	private String name;
	private String icon;
	private boolean status;
}
