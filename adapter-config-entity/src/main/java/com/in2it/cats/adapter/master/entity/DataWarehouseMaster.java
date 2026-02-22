package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "MASTER_DATA_WAREHOUSE")
public class DataWarehouseMaster {
    @Id
    private String id;
    private String type;
    private String icon;
    private String category;
    private String title;
}
