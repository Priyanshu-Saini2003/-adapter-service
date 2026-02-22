package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
@Document(collection = "MASTER_CLASSIFICATION_GROUP_BY")
public class GroupByMaster {

    @Id
    private String id;

    @Field("group_by_name")
    private String name;

    private boolean isCustom;
}
