package com.in2it.cats.adapter.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "rule_builder")
public class RuleBuilderEntity {

	@Id
	private String id;
	
//	Build Your Rule
	@Field("rule_type")
	private String ruleType;
	@Field("rule_name")
	private String ruleName;
	private List<MetricsStructure> metrics;
	@Field("dw_source_ids")
	private List<String> dwSourceIds;
	private List<DataPipelinesStructure> pipelines;
	private boolean status;
	@Field("severity_id")
	private String severityId;
	private String description;
	
//	Define Conditions
	@Field("builder_mode")
	private String builderMode;
	private Object conditions;
	private Object internalCondition;
//	for UI support
	@Field("conditions_for_preview")
	private Object conditionsForPreview;
	
//	Define Actions
	@Field("run_query_every")
	private long runQueryEvery;
	@Field("run_query_every_format")
	private String runQueryEveryFormat;
	@Field("search_within_last")
	private long searchWithinLast;
	@Field("search_within_last_format")
	private String searchWithinLastFormat;
	@Field("start_running")
	private String startRunning;
	private long time;
	@Field("action_condition_id")
	private String actionConditionId;
	private int value;
	@Field("trigger_an_alarm_for_each_event")
	private boolean triggerAnAlarmForEachEvent;	
	@Field("alarm_action_id")
	private List<String> alarmActionId;
	@Field("resolution_mode")
	private String resolutionMode;
	
	@Field("template_id")
	private String templateId;
	@Field("created_at")
	private long createdAt;
	@Field("updated_at")
	private long updatedAt;
	@Field("rule_id")
	private String ruleId;
	
	
}

