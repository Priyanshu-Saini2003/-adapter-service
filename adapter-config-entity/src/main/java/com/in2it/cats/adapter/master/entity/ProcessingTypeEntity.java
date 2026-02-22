package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@Document(collection = "MASTER_PROCESSING_TYPE")
public class ProcessingTypeEntity {
    @Id
    private String id;
    @Field(name = "name")
    @JsonProperty("processing_name")
    private String processingName;
    @Field(name = "image")
    private String image;

}
