package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class OnboardTenantDTO {
	
	@JsonProperty("product_name")
    private String productName;
	
    private String description;
}
