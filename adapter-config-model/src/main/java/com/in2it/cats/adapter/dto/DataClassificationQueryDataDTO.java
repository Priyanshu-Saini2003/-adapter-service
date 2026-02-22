package com.in2it.cats.adapter.dto;

import lombok.Data;

@Data
public class DataClassificationQueryDataDTO {
    private String logic;
    private String header;
    private String condition;
    private String[] keywords;
    
    // Below fields are created for only UI-Suport
    private Boolean uploadFile;
    private Boolean showSuggestion;
    private Object suggestedKeywords;
    
   
}
