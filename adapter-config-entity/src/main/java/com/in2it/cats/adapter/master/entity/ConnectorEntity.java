package com.in2it.cats.adapter.master.entity;

import java.io.Serializable;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "MASTER_CONNECTOR")
public class ConnectorEntity implements Serializable {

    @Id
    private String id;
    private String connectorName;
    private String protocolId;
    private String icon;
    private List<Object> formFields;
}