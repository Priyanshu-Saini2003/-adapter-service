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

@Document(collection = "normalization")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class NormalizationEntity extends Node {
    @Id
    private String id;

    @JsonProperty("header_mappings")
    private List<HeaderMappings> headerMappings;

    @Field("Normalized_data")
    private NormalizedData normalizedData;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HeaderMappings {

        @JsonProperty("header_name")
        private String headerName;

        @JsonProperty("maped_header_name")
        private String mappedHeaderName;

        @Field("data_type")
        private String dataType;

        @Field("data_value")
        private String dataValue;
        
        @Field("decimal_place")
		private String decimalPlace;

        @Field("use_thousand_separator")
        private boolean thousandSeparator;
        
        @Field("normalization_logic_type")
		private String normalizationLogicType;
        
        @JsonProperty("local")
        private String localValue;
        

        @JsonProperty("lookup_setting")
        private List<LookupSetting> lookupSetting;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LookupSetting {

        @Field("default_value")
        private String defaultValue;

        @Field("lookup_value")
        private String lookupValue;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NormalizedData{

        @Field("normalized_header")
        @JsonProperty("normalized_header")
        private List<Header> normalizedHeaders;

        @Field("normalized_logs")
        @JsonProperty("normalized_logs")
        private List<Map<String, Object>> normalizedLogs;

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
}