package com.in2it.cats.adapter.enums;

public enum ProtocolType {

    HTTP("HTTP(S)"),
    REST_API("REST API"),
    KAFKA_API("Kafka API"),
    KAFKA_STREAMS("Kafka Streams"),
    UDP("UDP"),
    ACTIVE_MQ("Active MQ"),
    SNMP_V1_V2("SNMP-V1&V2"),
    SNMP_V3("SNMP-V3"),
    TCP("TCP"),
    REST_API_V2("RESTAPIV2");

    private final String displayName;

    ProtocolType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ProtocolType fromDisplayName(String name) {
        for (ProtocolType type : values()) {
            if (type.displayName.equalsIgnoreCase(name)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown protocol type: " + name);
    }
}

