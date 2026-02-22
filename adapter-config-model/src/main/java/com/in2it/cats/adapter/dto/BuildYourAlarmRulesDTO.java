package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BuildYourAlarmRulesDTO {

	@JsonProperty("rule_type")
	private String ruleType;
	@JsonProperty("rule_name")
	private String ruleName;
	private List<MetricsDTO> metrics;
	@JsonProperty("dw_source_ids")
	private List<String> dwSourceIds;
	private List<DataPipelinesDTO> pipelines;
	private boolean status;
	@JsonProperty("severity_id")
	private String severityId;
	private String description;
}
