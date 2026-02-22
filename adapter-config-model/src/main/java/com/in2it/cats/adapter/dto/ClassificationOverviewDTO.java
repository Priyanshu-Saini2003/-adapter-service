package com.in2it.cats.adapter.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class ClassificationOverviewDTO {

	
     @JsonProperty("classification_setting")
	private List< ClassificationSetting> classificationSetting;
	
	@Data
	public static class ClassificationSetting{
		
		@JsonProperty("metric_category")
		List<MetricCategoryOverview> metricesCategory;
		
		@JsonProperty("header_list")
		private  List<HeaderList> headerList;
		
		@JsonProperty("query_data")
		private  List<QueryDataOverview> queryData;
		
	}
	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class HeaderList{

		@JsonProperty("field_name")
		private String fieldName;
		
		@JsonProperty("data_type")
		private String headerDataType;
	}
	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class QueryDataOverview{
		
		private String header;
		private String logic;
		private String condition;
		private String[] keywords;
	}
	
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MetricCategoryOverview {
        @JsonProperty("metric_category_name")
        private String metricCategoryName;

        @JsonProperty("metric_types")
        private List<MetricTypeOverview> metricType;

        private Boolean isCustom;
    }
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MetricTypeOverview {

        @JsonProperty("metric_type_name")
        private String metricTypeName;

        private Boolean isCustom;
    }
}
