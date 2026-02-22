package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;


public interface NodeConfigurationRepository extends MongoRepository<NodeConfigurationDataEntity, String> {

    Optional<NodeConfigurationDataEntity> findByNodeId(String nodeId);

    @Query("{ 'pipelineId': { $in: ?0 } }")
    List<NodeConfigurationDataEntity> findByPipelineId(List<String> pipelineIds);

    List<NodeConfigurationDataEntity> findAllByPipelineId(String pipelineId);

    List<NodeConfigurationDataEntity> findByPipelineId(String pipelineId);

    Optional<NodeConfigurationDataEntity> findByNodeIdAndPipelineId(String nodeId, String pipelineId);

    void deleteByIdIn(List<String> ids);

    void deleteByNodeIdIn(List<String> nodeId);

}
