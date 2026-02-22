package com.in2it.cats.adapter.master.entity;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "MASTER_DATA_INTEGRATION")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IntegrationMasterEntity {
	private String id;
	@Field("integration_name")
	private String integrationName;
	@Field("tool_name")
	private String toolName;
	@Field("integration_api")
	private List<IntegrationApi> integrationApi;
	
	
	@Data
	public static class IntegrationApi{
		
		private String url;
		private String method;
		@Field("integration_description")
		private String integrationDescription;
		@Field("parameters")
		private List<Parameter> parameters;
	}
	
	@Data
	public static class Parameter{
		private String name;
		@Field("data_type")
		private String dataType;
		private String value;
		private String mandatory;
	}
	
}
