package com.in2it.cats.adapter.master.entity;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "MASTER_ALARM_THRESHOLD_CONDITION")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlarmThresholdConditionEntity {

    private String id;

    @Field("name")
    private String name;

}