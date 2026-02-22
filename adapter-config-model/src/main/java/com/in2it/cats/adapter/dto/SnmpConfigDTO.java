package com.in2it.cats.adapter.dto;

import lombok.Data;

@Data
public class SnmpConfigDTO {


    private String connectionLabel;
    private String nodeOrInstance;
    private int port;

    private String snmpVersion;
    private String readCommunityString;
    private String writeCommunityString;


    private String securityName;
    private String securityLevel;
    private String authPassphrase;
    private String authProtocol;
    private String privacyPassphrase;
    private String privacyProtocol;
    private String engineId;
    private String contextEngineId;
    private String contextName;


    private int maxVarsPerPDU;
    private int ttl;
    private int maxRepetition;
    private String firstAndLastIPAddressRange;
    private int timeout;
    private int retries;
    private int maxRequestSize;


}


