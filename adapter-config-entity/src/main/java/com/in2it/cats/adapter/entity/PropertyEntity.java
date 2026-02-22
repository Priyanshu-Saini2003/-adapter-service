package com.in2it.cats.adapter.entity;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
public class PropertyEntity {

        @Field(name = "id")
        private String id;
        private String fieldName;
        private String description;
        private String dataType;
        private String validation;
        private boolean isModifiable;
        private boolean isHidden;
        private boolean isMandatory;
    }

