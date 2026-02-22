package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Document(collection = "MASTER_ADAPTER_ICONS")
@Data
public class AdapterIconEntity {
	
	@Id
	private String id;
	
	@Field("icon_name")
	private String iconName;
	
	@Field("icon_url")
	private String iconUrl;

}
