package com.in2it.cats.adapter.dto;

import java.util.LinkedHashMap;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SplitMapperTransformationDTO {

    private String sourceHeader;
    private String delimiter;
    private LinkedHashMap<String, Integer> splitHeaderIndexMapping;
}


