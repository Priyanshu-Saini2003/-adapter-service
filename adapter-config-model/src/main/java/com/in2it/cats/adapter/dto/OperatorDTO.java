package com.in2it.cats.adapter.dto;

import java.util.HashMap;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class OperatorDTO {


    private String id;

    private String label;

    private String operator;

    private String name;

    private String icon;

    private boolean status;

    @JsonProperty("type")
    private String type;

    @JsonProperty("subtype")
    private String subType;

    @JsonProperty("default_node_properties")
    private HashMap<String, Object> defaultNodeProperties;

    @JsonProperty("custom_node_properties")
    private HashMap<String, Object> customNodeProperties;
}
