package com.in2it.cats.adapter.master.entity;

import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Document(collection = "MASTER_DOMAIN")
@Data
@NoArgsConstructor
@ToString
@JsonIgnoreProperties({"source", "target"})
public class DomainEntity {
	private String id;
	private String name;
	
	public DomainEntity(String name)
	{
		this.name = name;
	}
}
