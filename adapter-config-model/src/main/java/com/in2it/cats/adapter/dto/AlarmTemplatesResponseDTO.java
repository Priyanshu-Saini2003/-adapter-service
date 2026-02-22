package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlarmTemplatesResponseDTO {

	private String id;
	private RuleSeverityMasterDTO severity;
	@JsonProperty("rule_name")
	private String ruleName;
	private boolean status;
	@JsonProperty("data_source")
	private List<String> dataSource;
	private List<String> pipeline;
	@JsonProperty("rule_type")
	private String ruleType;
	@JsonProperty("last_updated_time")
	private String lastUpdatedTime;
	private String author;
}
