package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ConnectionFilterDTO {
	
	@JsonProperty("Domains")
	private List<String> domain;
	
	@JsonProperty("Sub-Domains")
	private List<String> subDomain;

//	@JsonProperty("Connection Type")
//	private List<String> connectionType;
	
	@JsonProperty("Protocol")
	private List<String> protocol;
	
	@JsonProperty("Status")
	private List<String>  status;

	@JsonProperty("Data Lake Type")
	private List<String> dataLakeType;

	@JsonProperty("Index ID")
	private List<String> indexId;

	@JsonProperty("Adapter Name")
	private List<String> adapterName;

}
