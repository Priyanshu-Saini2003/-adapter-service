package com.in2it.cats.adapter.repo;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.DataMapperEntity;

public interface DataMapperRepository  extends MongoRepository<DataMapperEntity, String>{
	Optional<DataMapperEntity> findByNodeIdAndPipelineId(String nodeId, String pipelineId);
	Optional<DataMapperEntity> findByPreviousNodeIdAndPipelineId(String previousNodeId, String pipelineId);

}
