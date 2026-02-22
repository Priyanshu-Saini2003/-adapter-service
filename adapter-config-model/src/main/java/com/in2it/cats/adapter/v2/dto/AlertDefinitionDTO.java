package com.in2it.cats.adapter.v2.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlertDefinitionDTO {
    private String id;
    private String alertName;
    private String alertDescription;
    private String schemaName;
    private String source;
    private boolean isDraft;
    @Valid
    private AlertConfigurationDTO alertConfiguration;
    private RuleLogicDTO ruleLogic;
    private List<AlertActionDTO> alertActions;
    private AlertClearLogicDTO alertClearLogic;
    private List<String> eventClassificationIds;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AlertClearLogicDTO{
        private boolean isAutoClear;
        private String builderMode;
        private String query;
        private List<String> eventEntityHeaders;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AlertActionDTO{
        @JsonProperty("isRunbook")
        private boolean isRunbook;
        private String runbookId;
        private String runbookName;
        private String alertAction;
        private String tool;
        private String workflowType;
        private String integration;
        private String integrationDataId;
        private Long order;
        private Long waitTime;
        private String timeUnit;
        @JsonProperty("isAutoAction")
        private boolean auto;
    }


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RuleLogicDTO{
        private String ruleQuery;
        private Long runConditionTime;
        private String runConditionTimeUnit;
        private Long searchTime;
        private String searchTimeUnit;
        private List<String> eventEntityHeaders;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Validated
    public static class AlertConfigurationDTO{
        private String severity;
        private String groupBy;
        private List<String> category;
        private List<String> associatedSubCategory;
        private List<String> lowLevelCategory;
        private List<String> eventType;
        private List<String> mitreAttack;
        private boolean alertStatus;
        private Long alertWaitTime;
        private String timeUnit;

        @Min(value = 1, message = "Occurrence must be greater than 0")
        private int occurrence;
        private int serviceId;
        private int subServiceId;
    }
}
