package com.in2it.cats.adapter.master.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "MASTER_ALERT_SERVICE_SUBSERVICE_ID")
@Data
public class IServeServiceSubServiceMappingEntity {
    @Id
    private String id;
    private int serviceId;
    private int subServiceId;
    private String alertName;
}

