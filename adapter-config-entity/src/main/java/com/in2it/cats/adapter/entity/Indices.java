package com.in2it.cats.adapter.entity;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public  class Indices {
    @Field("index_name")
    private String indexName;
    @Field("alias")
    private String alias;
    @Field("is_custom")
    private boolean isCustom;
    @Field("is_process_data_insert")
    private boolean isProcessDataInsert;
}
