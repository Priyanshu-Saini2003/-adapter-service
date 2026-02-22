package com.in2it.cats.adapter.master.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "MASTER_PARSING_LOGIC_TYPE")
public class ParsingLogicTypeEntiy {

    @Id
    private String id;

    private String name;
}
