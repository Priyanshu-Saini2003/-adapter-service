package com.in2it.cats.adapter.v2.dto;

import java.util.List;

import lombok.Data;

@Data
public class AlertSummaryDTO {
    private String id;
    private String alertName;
    private String source;
    private List<String> alertAction;
    private String status;
    private List<String> eventType;
    private String groupBy;
    private List<String> category;
    private List<String> lowLevelCategory;
    private List<String> associatedSubCategory;
    private String severity;
    private String alertWaitTime;
    private String createdOn;
    private String alertType;
}

