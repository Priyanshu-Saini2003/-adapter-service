
package com.in2it.cats.adapter.entity;

import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.in2it.cats.adapter.v2.entity.Node;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Document(collection ="source_connection" )
public class SourceConnectionEntity extends Node {

	@Id
	private String id;

	@Field("index_name")
	private String indexName;

	@Field("connection_id")
	private String connectionId;

    @Field("pipeline_id")
    private String pipelineId;

}

