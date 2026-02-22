package com.in2it.cats.adapter.entity;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "stream_info")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StreamInfoEntity {

    private String id;
    @Field("connection_id")
    private String connectionId;

    @Field("stream_name")
    private String streamName;

    @Field("stream_description")
    private String streamDescription;

    @Field("stream_definition")
    private String streamDefinition;

    @Field("application_names")
    private List<String> applicationNames;


    @Field("is_deploy")
    private boolean isDeploy;

}
