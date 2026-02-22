package com.in2it.cats.adapter.master.entity;

import java.util.HashMap;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
@Document(collection = "MASTER_PROCESSOR_OPERATOR")
public class ProcessorOperatorMaster {
    @Id
    private String id;

    private String name;

    private String icon;

    private boolean status;

    @Field(name = "default_node_properties")
    HashMap<String, Object> defaultNodeProperties;

    @Field(name = "custom_node_properties")
    HashMap<String, Object> customNodeProperties;
}
