package com.in2it.cats.adapter.v2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlertQueryDTO {
	@JsonProperty("event_classification_id")
	private String eventClassificationId;
	private String query;
	
}
