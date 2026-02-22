package com.in2it.cats.adapter.repo;


import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.in2it.cats.adapter.entity.PipelineEntity;

public interface PipelineRepository extends MongoRepository<PipelineEntity, String> {
    boolean existsByPipelineNameAllIgnoreCase(String pipelineName);
    boolean existsByPipelineId(String pipelineID);
    PipelineEntity findByPipelineId(String pipelineID);
    List<PipelineEntity> findByIndexName(String indexName);

    List<PipelineEntity> findAllByPipelineIdIn(Set<String> pipelineId);

    List<PipelineEntity> findAllByConnectionId(String connectionId);

    @Query("{ 'nodes.id': ?0 }")
    Optional<PipelineEntity> findByNodeIdInNodes(String nodeId);

    @Query("{ 'group_id': ?0 }")
    List<PipelineEntity> findAllByGroupId(String groupId);
    
    Page<PipelineEntity> findByConnectionId(String connectionId, Pageable pageable);

    @Query("{ 'group_id': ?0 }")
    List<PipelineEntity> findAllByGroupIds(String groupId, Sort sort);

    @Query("{ 'pipelineStatus.$id': ?0 }")
    List<PipelineEntity> findPipelineStatusById(ObjectId id);
    
    @Query("{ 'connectionId': ?0, 'pipelineStatus.$id': ?1 }")
    List<PipelineEntity> findByConnectionIdAndPipelineStatusId(String connectionId, ObjectId pipelineStatusId);
    
    List<PipelineEntity> findByConnectionIdAndPipelineStatus(String connectionId, String pipelineStatus);
    
    List<PipelineEntity> findAllByConnectionIdIn(Set<String> connectionIds);
    
    Page<PipelineEntity> findAllByPipelineIdInAndPipelineStatus(Set<String> pipelineId, String pipelineStatus, Pageable pageable);
    
    boolean existsByPipelineIdInAndPipelineStatus(Set<String> pipelineId, String pipelineStatus);
    
    Page<PipelineEntity> findAllByPipelineIdIn(Set<String> pipelineIds, Pageable pageable);
}

