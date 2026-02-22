package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SubDomainDTO {

	private String id;

	@JsonProperty("name")
	private String subDomainName;

	@JsonProperty("domain_id")
	private String domainId;

}
