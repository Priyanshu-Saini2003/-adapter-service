package com.in2it.cats.adapter.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document("indices_sequence")
public class IndicesSequenceEntity {

    @Id
    private String id;
    private long seq;

}
