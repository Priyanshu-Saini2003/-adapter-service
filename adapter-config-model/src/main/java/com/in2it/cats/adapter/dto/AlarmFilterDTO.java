package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlarmFilterDTO {
	
	
	private String severity;
	@JsonProperty("rule_type")
	private String ruleType;
	@JsonProperty("last_updated_time")
	private long lastUpdatedTime;
}
