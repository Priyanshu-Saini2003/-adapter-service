package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class RuleTemplateEditDTO {

    private String id;

    // PAGE 1
    @JsonProperty("rule_id")
    private String ruleId;

    @JsonProperty("rule_type")
    private RuleTypeDTO ruleType;

    @JsonProperty("rule_name")
    private String ruleName;

    private String description;

    @JsonProperty("dw_source")
    private List<DataLakeMasterDTO> dwSource;

    @JsonProperty("data_pipelines")
    private List<DataPipelinesStructureDTO> pipelines;

    private List<MetricsStructureDTO> metrics;

    private RuleSeverityMasterDTO severity;

    private boolean status;

    // PAGE 2

    @JsonProperty("builder_mode")
    private BuilderModeDTO builderMode;

    private Object conditions;

    // PAGE 3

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
    private AlarmThresholdConditionDTO alarmThresholdConditionEntity;

    private int value;

    @JsonProperty("trigger_an_alarm_for_each_event")
    private boolean triggerAnAlarmForEachEvent;

    @JsonProperty("alarm_action_id")
    private List<MasterDataDTO> alarmTypeMaster;
    
    @JsonProperty("resolution_mode")
    private MasterDataDTO resolutionMode;
}
