package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class FilterDTO {

	@JsonProperty("Domains")
	private List<String> domain;
	@JsonProperty("Sub-Domains")
	private List<String> subDomain;
	@JsonProperty("Category")
	private List<String> category;
	@JsonProperty("Processing Type")
	private List<String> processingType;
	@JsonProperty("Protocol")
	private List<String> protocol;
	@JsonProperty("Status")
	private List<Boolean> status;
	@JsonProperty("Adapter Type")
	private String type;

}
