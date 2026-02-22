package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProcessingTypeDTO {
	
    private String id;
    
    @JsonProperty("processing_name")
    private String processingName;
    
    private String image;

}
