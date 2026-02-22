package com.in2it.cats.adapter.dto;

import lombok.Data;

@Data
public class ElasticSearchFilterDTO {

    private String field;
    private String value;
}
