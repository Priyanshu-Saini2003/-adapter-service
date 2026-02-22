package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "MASTER_CONTENT_TYPE")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContentTypeEntity {
    @Id
    private String id;
    private String name;
}
