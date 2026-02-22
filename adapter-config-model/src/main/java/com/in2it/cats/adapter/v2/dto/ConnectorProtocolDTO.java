package com.in2it.cats.adapter.v2.dto;

import java.util.Map;

import lombok.Data;

@Data
public class ConnectorProtocolDTO {

    private String connectorType;
    private ConnectorProtocolDetailsDTO connectorProtocolDetails;

    @Data
    public static class ConnectorProtocolDetailsDTO {
        private String connectionName;
        private String batchEnd;
        private String schedule;
        private String url;
        private String method; // GET, POST, PUT, PATCH, DELETE
        private Map<String, String> headers;
        private Map<String, String> parameters;
        private Object body; // String or JSON object
        private String contentType;
        private Integer timeout;
        private Integer retryCount;
        private AuthType authType = AuthType.NONE;
        private AuthCredentialsDTO authCredentials;
        private boolean sslVerify = true;
        private String trustStorePassword;
        private String keyStorePassword;
        private String keyPassword;
        private String protocol;
        private boolean hostnameVerification = true;
        public enum AuthType {NONE, BASIC, BEARER, API_KEY}
    }

    @Data
    public static class AuthCredentialsDTO {
        private String username; // BASIC
        private String password; // BASIC
        private String token;    // BEARER
        private String key;      // API_KEY
        private String headerName;
    }
}
