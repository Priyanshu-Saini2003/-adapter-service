package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@Document(collection = "MASTER_TAG")
public class TagEntity {

    @Id
    private String id;
    @Field(name = "name")
    @JsonProperty("tag_name")
    private String tagName;
}
