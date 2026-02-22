package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DataClassificationDetailsDTO {

    private List<DataClassificationHeaderDataDTO> headers;
    @JsonProperty("query_data")
    private List<DataClassificationQueryDataDTO> queryData;
    @JsonProperty("metrices_category")
    List<MetricesCategoryDTO> metricesCategory;
    @JsonProperty("group_by")
    private String classificationGroupBy;
    
    
    // Below fields are created for only UI-Suport
    private String catSearchStr;       
    private String typeSearchStr;		
    private String groupSearchStr;		
    private Boolean add_metric_cat;		
    private Boolean add_group_cat;		
    private Boolean is_category_exists;	
    private Boolean is_group_exists;	
    private Boolean showCatDropdown;	
    private Boolean showTypeDropdown;	
    private Boolean showGroupDropdown;	
    private Boolean isSubmitted;
    private Boolean isEdit;
    private Boolean showDetails;
    private Object metricDropdown;		
    private Object groupDropdown;		
    private Object metrics_category;
    private Object metrics_type;
    
    

}
