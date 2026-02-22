package com.in2it.cats.adapter.master.entity;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document("MASTER_RETENTION_POLICY")
public class DataLakeRetentionPolicyEntity {

    private String id;
    private String dataLakeId;
    private int retentionDays;
    private double retentionSize;
    private double availableSize;
    private double totalDataLakeSize;
    private boolean isArchivalEnable;
    private boolean isActive;
}
