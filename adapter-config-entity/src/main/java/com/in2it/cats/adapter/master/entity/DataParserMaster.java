package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Document(collection = "MASTER_DATA_PARSER")
@Data
public class DataParserMaster {

	@Id
	private String id;
	@Field("chunk_type")
	private String chunkType;
	private String oem;
	private String name;
	private String pattern;
}
