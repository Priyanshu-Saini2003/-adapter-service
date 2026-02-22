package com.in2it.cats.adapter.entity;

import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;
import com.in2it.cats.adapter.v2.entity.DataScriptEntity;
import com.in2it.cats.adapter.v2.entity.Node;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Document(collection ="node_configuration_data")
public class NodeConfigurationDataEntity extends Node {

	@Id
	private String id;

	@Field("pipeline_id")
	private String pipelineId;

	@Field("node_id")
	private String nodeId;

	@Field("previous_node_id")
	private String previousNodeId;

	@Field("action")
	private String action; //parse or unparse

	@Field("sample_index_name")
	private String sampleIndexName;

	@DBRef(lazy = true)
	@Field("source")
	private SourceConnectionEntity sourceConnectionEntity;
 
//	@DBRef(lazy = true)
//	@Field("buckets")
//	private BucketsEntity bucketsEntity;
 
	@DBRef(lazy = true)
	@Field("bucket_parsing")
	private ParsingEntity parsingEntity;

	@DBRef(lazy = true)
	@Field("normalization")
	private NormalizationEntity normalizationEntity;
 
	@DBRef(lazy = true)
	@Field("classification")
//	private ClassificationEntity classificationEntity;
	private ClassificationV2Entity classificationV2Entity;
 
	@DBRef(lazy=true)
	@Field("warehouseIndexSet")
	private WarehouseIndexSetEntity warehouseIndexSetEntity;
 
	@DBRef(lazy = true)
	@Field("dataMapper")
	private DataMapperEntity dataMapperEntity;

	@DBRef(lazy = true)
	@Field("dataScript")
	private DataScriptEntity dataScriptEntity;
}
