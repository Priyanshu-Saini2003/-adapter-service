package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "MASTER_DATA_ACTION_ALERT")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActionAlertEntity {

	@Id
	private String id;
	
	@Field("action_alert")
	private String name;
}
