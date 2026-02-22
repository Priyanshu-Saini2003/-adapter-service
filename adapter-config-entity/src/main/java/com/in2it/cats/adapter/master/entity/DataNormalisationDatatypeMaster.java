package com.in2it.cats.adapter.master.entity;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "MASTER_DATA_NORMALIZATION_DATATYPE")
public class DataNormalisationDatatypeMaster {
    private String id;
    private String name;
    private boolean status;
}
