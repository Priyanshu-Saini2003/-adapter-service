package com.in2it.cats.adapter.dto;

import java.util.List;

import lombok.Data;
@Data
public class CloudwatchConnectionDetails {
    private String logGroup;
    private List<String> logStreamWildCards;
    private String domain;
    private List<String> subDomains;
    private String oem;
    private String categorization;
    private String chunkType;
    private String connectionName;
    
}
 