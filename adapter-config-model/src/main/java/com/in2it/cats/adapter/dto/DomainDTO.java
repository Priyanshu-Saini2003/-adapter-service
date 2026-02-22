package com.in2it.cats.adapter.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DomainDTO {
	
	private String id;
	private String name;
	
	public DomainDTO(String name)
	{
		this.name = name;
	}

}
