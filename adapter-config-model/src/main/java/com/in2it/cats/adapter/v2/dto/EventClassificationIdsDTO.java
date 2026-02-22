package com.in2it.cats.adapter.v2.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventClassificationIdsDTO {
	@JsonProperty("event_classification_id")
	private List<String> eventClassificationId;
}
