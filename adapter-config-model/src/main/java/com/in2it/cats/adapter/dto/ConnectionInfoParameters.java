package com.in2it.cats.adapter.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class ConnectionInfoParameters {

    private String alias;
    private String chunkType;
    private String domain;
    private List<String> subDomains;
    private String oem;
    private String categorization;
    private List<String> topics;
    private String connectionName;
    private String logGroup;
    private String fileLocation;
    private String fileSeparator;
    private List<String> tags;

}
