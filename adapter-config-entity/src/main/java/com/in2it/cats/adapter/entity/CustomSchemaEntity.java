package com.in2it.cats.adapter.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Document(collection = "custom_schema")
@Data
public class CustomSchemaEntity {

    @Id
    private String id;

    @Field("pipeline_id")
    private String pipelineId;

    @Field("node_id")
    private String nodeId;

    @Field("schema_name")
    private String schemaName;

    @Field("is_active")
    private Boolean isActive;

    private String description;

    @Field("default_headers")
    private List<DefaultHeaders> defaultHeaders;

    @Data
    public class DefaultHeaders {

        private String fields;

        @Field("data_type")
        private String dataType;

        private String description;

    }

}
