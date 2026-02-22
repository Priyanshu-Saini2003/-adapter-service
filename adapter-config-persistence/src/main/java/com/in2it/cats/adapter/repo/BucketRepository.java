package com.in2it.cats.adapter.repo;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.BucketEntity;


public interface BucketRepository extends MongoRepository<BucketEntity, String> {

    BucketEntity findByPipelineIdAndConnectionId(String pipelineId, String connectionId);

    Optional<BucketEntity> findByNodeIdAndPipelineId(String nodeId, String pipelineId);

    Optional<BucketEntity> findByPipelineId(String pipelineId);

    BucketEntity findByNodeIdAndPipelineIdAndConnectionId(String nodeId, String pipelineId, String connectionId);
}
