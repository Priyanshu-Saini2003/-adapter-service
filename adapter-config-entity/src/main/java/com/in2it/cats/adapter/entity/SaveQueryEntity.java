package com.in2it.cats.adapter.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "parsing_query")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SaveQueryEntity {

    @Id
    private String id;

    @Field("query_name")
    @JsonProperty("query_name")
    private String queryName;

    @Field("applied_query")
    @JsonProperty("applied_query")
    private String appliedQuery;
}
