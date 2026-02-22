package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActionDefinitionDTO {

	@JsonProperty("run_query_every")
	private long runQueryEvery;
	@JsonProperty("run_query_every_format")
	private String runQueryEveryFormat;
	@JsonProperty("search_within_last")
	private long searchWithinLast;
	@JsonProperty("search_within_last_format")
	private String searchWithinLastFormat;
	@JsonProperty("start_running")
	private String startRunning;
	private long time;
	@JsonProperty("action_condition_id")
	private String actionConditionId;
	private int value;
	@JsonProperty("trigger_an_alarm_for_each_event")
	private boolean triggerAnAlarmForEachEvent;	
	@JsonProperty("alarm_action_id")
	private List<String> alarmActionId;
	@JsonProperty("resolution_mode")
	private String resolutionMode;
}
