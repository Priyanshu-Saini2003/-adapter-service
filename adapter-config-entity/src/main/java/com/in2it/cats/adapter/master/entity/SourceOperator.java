package com.in2it.cats.adapter.master.entity;

import java.util.HashMap;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection ="MASTER_SOURCE_OPERATORS" )
public class SourceOperator {

	@Id
    private String id;
	
    @Field("source_name")
    @JsonProperty("source_name")
    private String sourceName;
    
    private boolean status;
    
    private String icon;
    
    @JsonProperty("source_category_id")
    @Field("source_category_id")
    private String sourceCategory;

    @Field("default_node_properties")
    @JsonProperty("default_node_properties")
    private HashMap<String, Object> defaultNodeProperties;

    @Field("cstom_node_properties")
    @JsonProperty("custom_node_properties")
    private HashMap<String, Object> customNodeProperties;
}
