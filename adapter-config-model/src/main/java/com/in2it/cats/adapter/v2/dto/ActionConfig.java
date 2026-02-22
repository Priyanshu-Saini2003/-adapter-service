package com.in2it.cats.adapter.v2.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActionConfig {
    private String alertAction;
    private String tool;
    private String workflowType;
    private String integration;
    private int order;
    private int waitTime;
    private String waitTimeFormat;
    private boolean isRunbook;
    private String runbookId;
    private boolean auto;
    private String runbookName;
    private String workflow;

    private Map<String,Object> iServeMappingMaster;
    private Map<String,String> headerMappings;
}