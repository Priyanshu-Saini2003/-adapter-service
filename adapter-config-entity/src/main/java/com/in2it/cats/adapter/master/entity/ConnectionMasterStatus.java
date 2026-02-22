package com.in2it.cats.adapter.master.entity;


import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "MASTER_CONNECTION_STATUS")
public class ConnectionMasterStatus {

	@Id
	String id;
	String icon;
	String name;

}


