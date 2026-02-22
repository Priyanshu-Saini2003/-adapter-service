package com.in2it.cats.adapter.v2.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlertConfig {
    private String id;
    List<String> eventEntityHeaders;
    private List<IndexConfig> indexes;
    private String queryInString;
    private String alertName;
    private String severity;
    private List<String> category;
    private List<String> subcategory;
    private List<String> associatedCategory;
    private List<String> lowLevelCategory;
    private String groupBy;
    private List<String> mitreAttack;
    private int alertWaitTime;
    private String alertWaitTimeFormat;
    private int runConditionEvery;
    private String runConditionEveryFormat;
    private int searchLastWithin;
    private String searchLastWithinFormat;
    private String eventClassificationId;
    private String clearEventQuery;
    List<String> clearEventEntityHeaders;
    private int serviceId;
    private int subServiceId;
    private int occurrence;
}