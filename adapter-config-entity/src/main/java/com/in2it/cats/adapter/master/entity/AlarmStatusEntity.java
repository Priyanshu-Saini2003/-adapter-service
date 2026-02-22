package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;


@Data
@Document(collection = "MASTER_ALARM_STATUS")
public class AlarmStatusEntity {
	
	@Id
	private String id;
	private String name;

}
