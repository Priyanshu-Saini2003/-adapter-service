package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;


@Document(collection = "MASTER_PARSER_TYPE")
@Data
public class ParserTypeMasterData {

	@Id
	private String id;
	private String name;
	private String icon;
	private boolean status;
}
