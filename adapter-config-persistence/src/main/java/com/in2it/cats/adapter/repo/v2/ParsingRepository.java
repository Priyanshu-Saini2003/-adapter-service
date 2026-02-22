package com.in2it.cats.adapter.repo.v2;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.v2.entity.ParsingEntity;

public interface ParsingRepository extends MongoRepository<ParsingEntity,String> {
    Optional<ParsingEntity> findByNodeIdAndPipelineId(String nodeId, String pipelineId);
}
