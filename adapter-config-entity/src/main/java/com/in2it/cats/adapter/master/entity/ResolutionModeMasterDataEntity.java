package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;


@Document(collection = "MASTER_RESOLUTION_MODE_DATA")
@Data
public class ResolutionModeMasterDataEntity {

	@Id
	private String id;
	@Field("name")
	private String name;
}
