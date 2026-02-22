package com.in2it.cats.adapter.dto;


import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.in2it.cats.adapter.v2.dto.AuthCredentials;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class ConnectionInfoParametersAPI {
	private String alias;
    private String chunkType;
    private String domain;
    private String subDomain;
    private String oem;
    private String categorization;
    private String connectionName;
	private String protocol;
	

    private boolean schedule;
    @JsonFormat(pattern = "yyyy/MM/dd hh:mm a")
    private LocalDateTime start;
    @JsonFormat(pattern = "yyyy/MM/dd hh:mm a")
    private LocalDateTime end;
    private long scheduleTime;
    private String scheduleUnit;
    private String url;
    private String method; // GET, POST, PUT, PATCH, DELETE, etc.
    private List<Parameters> headers;
    private List<Parameters> queryParameters;
    private Object body; // can be String or JSON object
    private String contentType;
    private long timeout;
    private String timeOutUnit;
    private int retryCount;
    private AuthType authType = AuthType.NONE;
    private AuthCredentials authCredentials;                  // auth type cantain these object 
    private boolean sslVerify = true;
    private String trustStorePassword;
    private String keyStorePassword;
    private String keyPassword;
  
    private boolean hostnameVerification = true;
    private String certificateFile;
    private String truststoreFile;
    private String keyStoreFile;
    private String sslTslProtocol;
    public enum AuthType {NONE, BASIC, BEARER, API_KEY}
    
    @Data
    @AllArgsConstructor
    public static class Parameters{
    	private String key;
    	private String value;
    	private String type;
    	
    }

  
}