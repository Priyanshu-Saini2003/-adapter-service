package com.in2it.cats.adapter.repo.v2;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;

public interface ClassificationV2Repository extends MongoRepository<ClassificationV2Entity,String> {
	
	Optional<ClassificationV2Entity> findByNodeId(String nodeId);
	
	Optional<ClassificationV2Entity> findByNodeIdAndPipeleineId(String nodeId, String pipeleineId);


}
