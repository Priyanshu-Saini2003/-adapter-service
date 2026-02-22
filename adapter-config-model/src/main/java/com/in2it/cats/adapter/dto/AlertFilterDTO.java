package com.in2it.cats.adapter.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlertFilterDTO {
    private List<String> evenId;
    private List<String> eventClassificationName;
    private List<String> origin;
    private List<String> schema;
    private List<String> groupBy;
    private List<String> category;
    private List<String> lowLevelCategory;
    private List<String> associateSubCategory;
    private List<String> createdData;
    private List<String> lastUpdated;
    private int page;
    private int size;
    private String searchValue;
}
