package com.in2it.cats.adapter.v2.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "alert_definition")
public class AlertDefinitionEntity {
    @Id
    private String id;
    private String alertName;
    private String alertDescription;
    private String source;
    private String schemaName;
    private String status;
    private String alertType;
    private List<String> eventClassificationIds;
    private AlertConfiguration alertConfiguration;
    private RuleLogic ruleLogic;
    private List<AlertAction> alertActions;
    private AlertClearLogic alertClearLogic;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AlertClearLogic{
        private boolean isAutoClear;
        private String builderMode;
        private String query;
        private List<String> eventEntityHeaders;
    }

   @Data
   @AllArgsConstructor
   @NoArgsConstructor
    public static class AlertAction{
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
       private boolean auto;
    }


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RuleLogic{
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
    public static class AlertConfiguration{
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
        private int occurrence;
        private int serviceId;
        private int subServiceId;
    }
}
