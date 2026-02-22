package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Document(collection = "MASTER_ADAPTER_OEM")
@Data
public class AdapterOemMaster {

	@Id
	private String id;
	private String name;
}
