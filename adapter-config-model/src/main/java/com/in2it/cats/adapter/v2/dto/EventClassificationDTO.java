package com.in2it.cats.adapter.v2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventClassificationDTO {

    private String id;

    @JsonProperty("event_classification_name")
    private String eventClassificationName;

    @JsonProperty("schema_name")
    private List<SchemaName> schemaName;

    @JsonProperty("builder_mode")
    private BuilderMode builderMode;

    @JsonProperty("event_clear_condition")
    private EventClearCondition eventClearCondition;

    @JsonProperty("event_classification_tagging")
    private EventClassificationTagging eventClassificationTagging;

    @JsonProperty("framework_mapping")
    private String frameworkMapping;

    @JsonProperty("techniques")
    private List<Object> techniques;

    @JsonProperty("is_status")
    private boolean isStatus;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BuilderMode {

        @JsonProperty("selected_builder_mode")
        private String selectedBuilderMode;

        @JsonProperty("event_entity_headers")
        private List<String> eventEntityHeaders;

        @JsonProperty("query")
        private String query;

        @JsonProperty("builder_data")
        private Object builderData;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EventClassificationTagging {

        @JsonProperty("category")
        private List<String> category;

        @JsonProperty("associated_sub_category")
        private List<String> associatedSubCategory;

        @JsonProperty("low_level_category")
        private List<String> lowlevelCategory;

        @JsonProperty("event_type")
        private List<String> eventType;

        @JsonProperty("group_by")
        private String groupBy;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EventClearCondition {

        @JsonProperty("selected_builder_mode")
        private String selectedBuilderMode;

        @JsonProperty("event_entity_headers")
        private List<String> eventEntityHeaders;

        @JsonProperty("query")
        private String query;

        @JsonProperty("clear_event_wait_time")
        private long clearEventWaitTime;

        @JsonProperty("clear_event_wait_time_unit")
        private String clearEventWaitTimeUnit;

        @JsonProperty("is_clear_event_wait")
        private boolean clearEventWaitApplied;

        @JsonProperty("logic")
        private String logic;

        @JsonProperty("is_logic")
        private boolean logicApplied;

        @JsonProperty("occurence")
        private long occurence;

        @JsonProperty("is_soccurence")
        private boolean occurenceApplied;

        @JsonProperty("edit_builder_data")
        private Object editBuilderData;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SchemaName {

        private boolean flag;

        private String schema;

        @JsonProperty("index_name")
        private String indexName;
    }
}
