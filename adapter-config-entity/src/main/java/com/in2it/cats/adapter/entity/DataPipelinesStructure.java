package com.in2it.cats.adapter.entity;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataPipelinesStructure {

	@Field("source_id")
	private String sourceId;
	@Field("pipeline_ids")
	private List<String> pipelineIds;
}

