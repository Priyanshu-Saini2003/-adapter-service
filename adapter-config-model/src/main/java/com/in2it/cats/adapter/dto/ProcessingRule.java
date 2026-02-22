package com.in2it.cats.adapter.dto;

import java.util.List;
import java.util.Map;

import lombok.Data;
import lombok.ToString;

@ToString
@Data
public class ProcessingRule {

    private String ruleId;
    private String oid;
    private String eventClassificationID;
    private String query1;
    private String query2;
    private String query1Json;
    private String query2Json;
    private Object extraJson;
    private Map<String, Map<String, String>> iServeCiDetailsMapping;
    private long occurrenceCount;
    private long clearTimeInSeconds;
    private String conditionType; // "AND" or "OR"
    private List<String> eventEntityHeaders;
}
