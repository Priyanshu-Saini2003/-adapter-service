package com.in2it.cats.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class RuleAlarmDTO {


//	Build Your Rule
	@JsonProperty("alarm_rule")
	private BuildYourAlarmRulesDTO alarmRule;
	
//	Define Conditions
	@JsonProperty("condition_definition")
	private ConditionDefinitionDTO conditionDefinition;
	
//	Define Actions
	@JsonProperty("action_definition")
	private ActionDefinitionDTO actionDefinition;
	
}
