package com.in2it.cats.adapter.v2.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class FrameworkMappingDropdownDTO {
	
	
    @JsonProperty("event_category")
	private List<String> eventCategory;

    @JsonProperty("associated_subcategory")
	private	List<String> associatedSubcategory;
  
    @JsonProperty("low_level_category")
	private List<String> lowLevelCategory;
}
