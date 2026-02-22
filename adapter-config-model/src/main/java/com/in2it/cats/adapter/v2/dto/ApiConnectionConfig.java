package com.in2it.cats.adapter.v2.dto;

import java.util.Map;

import lombok.Data;

@Data
public class ApiConnectionConfig {

    private String url;
    private String method; // GET, POST, PUT, PATCH, DELETE, etc.
    private Map<String, String> headers;
    private Map<String, String> parameters;
    private Object body; // can be String or JSON object
    private String contentType;
    private Integer timeout;
    private Integer retryCount;
    private AuthType authType = AuthType.NONE;
    private AuthCredentials authCredentials;
    private boolean sslVerify = true;
    private String trustStorePassword;
    private String keyStorePassword;
    private String keyPassword;
    private String protocol;
    private boolean hostnameVerification = true;
    public enum AuthType {NONE, BASIC, BEARER, API_KEY}
}
