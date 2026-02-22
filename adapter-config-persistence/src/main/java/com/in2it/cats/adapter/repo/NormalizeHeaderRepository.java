package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.NormalizeHeaderEntity;

public interface NormalizeHeaderRepository extends MongoRepository<NormalizeHeaderEntity, String> {

    Optional<NormalizeHeaderEntity> findByPipelineIdAndNodeId(String pipelineId, String nodeId);

    List<NormalizeHeaderEntity> findByNodeIdAndPipelineId(String nodeId, String pipelineId);
}
