package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProtocolDTO {
	
	private String id;
	
	@JsonProperty("protocol_name")
    private String protocolName;
	
	@JsonProperty("processing_type_id")
    private String processingTypeId;

}
