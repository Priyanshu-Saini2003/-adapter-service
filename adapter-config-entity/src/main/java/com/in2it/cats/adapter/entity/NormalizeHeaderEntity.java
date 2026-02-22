package com.in2it.cats.adapter.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "normalization")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NormalizeHeaderEntity {
    @Id
    private String id;

    @Field("header_name")
    private String headerName;

    @Field("maped_header_name")
    private String mapedHeaderName;

    @Field("data_type")
    private String dataType;

    @Field("data_value")
    private String dataValue;

    @Field("node_id")
    private String nodeId;

    @Field("pipeline_id")
    private String pipelineId;

    @Field("index_name")
    private String indexName;

    @Field("lookup_setting")
    private List<LookupSetting> lookupSetting;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LookupSetting {
        @Field("default_value")
        private String defaultValue;
        @Field("lookup_value")
        private String lookupValue;


    }

}