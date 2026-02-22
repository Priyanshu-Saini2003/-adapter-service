package com.in2it.cats.adapter.enums;

public enum ApplicationNameEnum {

    SOURCE_ELASTIC("Source Elastic"),
    SINK_ELASTIC("Sink Elastic"),
    PROCESSOR("Processor"),
    CLASSICFICATION("Classification"),
    DATA_MAPPER("Data Mapper"),
    NORMALIZATION("Normalization"),
    SCRIPT_PROCESSOR("Script Processor"),

    SOURCE_KAFKA_STREAM("Kafka Streams"),
    SOURCE_KAFKA_API("Kafka API"),
    SOURCE_ACTIVEMQ("Active MQ"),
    SOURCE_UDP("UDP"),
    SOURCE_TCP("TCP"),
    SOURCE_SNMPV1V2("SNMP-V1&V2"),
    SOURCE_SNMPV3("SNMP-V3"),
    SOURCE_HTTP("HTTP"),
    SOURCE_CLOUDWATCH("AWS CloudWatch"),
    REST_API("REST API"),
    REST_API_V2("RESTAPIV2"),
    RULE_BUILDER_ENGINE("Rule Builder"),
    JSON_PROCESSOR("JsonProcessor"),
    SYSLOG_PROCESSOR("Syslog Processor"),
    XML_TO_JSON_PROCESSOR("XmlToJsonProcessor"),
    SOURCE_FTP("FTP");


    private final String name;

    ApplicationNameEnum(String key) {
        this.name = key;
    }

    public String getValue() {
        return name;
    }

    public static ApplicationNameEnum fromName(String name) {
        for (ApplicationNameEnum protocol : values()) {
            if (protocol.getValue().equalsIgnoreCase(name)) {
                return protocol;
            }
        }
        throw new IllegalArgumentException("Unsupported protocol: " + name);
    }


}
