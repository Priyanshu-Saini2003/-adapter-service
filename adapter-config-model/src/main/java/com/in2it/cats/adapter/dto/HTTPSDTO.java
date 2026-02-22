package com.in2it.cats.adapter.dto;

import lombok.Data;

@Data
public class HTTPSDTO {

    private String connLabel;
    private String instance;
    private String httpMethod;
    private String url;
    private long interval;
    private String contentType;
    private String authenticationType;
    private String token;
    private String prefix;
    private String header;
    private String overrideSource;
    private String encoding;
    private String certPassword;
    private boolean flattenJson;
}
