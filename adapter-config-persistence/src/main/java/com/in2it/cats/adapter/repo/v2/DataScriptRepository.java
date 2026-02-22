package com.in2it.cats.adapter.repo.v2;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.v2.entity.DataScriptEntity;


public interface DataScriptRepository extends MongoRepository<DataScriptEntity, String>{

	Optional<DataScriptEntity> findByPipelineIdAndNodeId(String pipelineId, String nodeId);
}
