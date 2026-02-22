package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "MASTER_DATA_INTEGRATION_TOOL")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InegrationToolEntity {

	@Id
	private String id;
	private String name; 
	private String icon;
	@Field("integration_domain_name")
	private String integrationDomainName;
	@Field("alert_action")
	private String alertAction;
}
