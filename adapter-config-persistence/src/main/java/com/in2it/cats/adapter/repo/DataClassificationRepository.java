package com.in2it.cats.adapter.repo;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.DataClassification;


public interface DataClassificationRepository extends MongoRepository<DataClassification, String> {
	
	Optional<DataClassification> findByPipelineIdAndNodeId(String pipelineId, String nodeId);
}
	