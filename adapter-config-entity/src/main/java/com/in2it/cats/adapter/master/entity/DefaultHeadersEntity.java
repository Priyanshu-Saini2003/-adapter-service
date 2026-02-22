package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Document(collection = "MASTER_FOR_DEFAULT_HEADERS_DATA_MAPPER")
@Data
public class DefaultHeadersEntity {

    @Id
    private String id;

    private String fields;

    @Field("data_type")
    private String  dataType;

    private String description;
}
