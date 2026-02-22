package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Document(collection = "MASTER_CATEGORY")
@Data
@NoArgsConstructor
@ToString
public class CategoryEntity {
    @Id
    private String id;
    @Field(name = "name")
    @JsonProperty("name")
    private String categoryName;

}
