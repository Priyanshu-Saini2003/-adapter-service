package com.in2it.cats.adapter.entity;

import java.util.List;
import java.util.Map;

import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.in2it.cats.adapter.v2.entity.Node;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "data_classification")
public class ClassificationEntity extends Node {

    @Id
    private String id;
    @Field("classified_details")
    private List<ConfigurationDetails> details;
    @Field("classified_data")
    private ClassifiedData classifiedData;

    @Data
    public static class ConfigurationDetails {

        private List<HeaderData> headers;

        @Field("query_data")
        private List<QueryData> queryData;

        @Field("metric_category")
        List<MetricCategory> metricesCategory;

        @Field("group_by")
        private String groupBy;
        
        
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

    @Data
    public static class HeaderData {
        @Field("header_name")
        private String headerName;
        @Field("header_data_type")
        private String headerDataType;
        
        // Below fields are created for only UI-Suport
        private String fieldName;
        private Boolean active;
        private Boolean isSelected;
    }

    @Data
    public static class QueryData {
        private String logic;
        private String header;
        private String condition;
        private String[] keywords;
        
        // Below fields are created for only UI-Suport
        private Boolean uploadFile;
        private Boolean showSuggestion;
        private Object suggestedKeywords;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ClassifiedData {

        @Field("classified_header")
        @JsonProperty("classified_header")
        private List<Header> classifiedHeaders;

        @Field("classified_logs")
        @JsonProperty("classified_logs")
        private List<Map<String, Object>> classifiedLogs;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Header{
		private String fieldName;

		private String headerName;

		@JsonProperty("active")
		private boolean isActive;

		private String dataType;
	}

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MetricCategory {
        @Field("metric_category_name")
        private String metricCategoryName;

        @Field("metric_types")
        private List<MetricType> metricType;

        private Boolean isCustom;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MetricType {

        @Field("metric_type_name")
        private String metricTypeName;

        private Boolean isCustom;
    }
}
