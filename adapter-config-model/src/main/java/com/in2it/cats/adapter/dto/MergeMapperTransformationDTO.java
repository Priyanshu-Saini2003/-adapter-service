package com.in2it.cats.adapter.dto;

import java.util.ArrayList;

import lombok.Data;

@Data
public class MergeMapperTransformationDTO {

    private ArrayList<String> sourceHeaderList;
    private String destinationHeader;
    private String delimiter;


}
