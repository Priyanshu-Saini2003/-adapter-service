package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Set;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.entity.SourceConnector;


@Repository
public interface SourceConnectorRepo extends MongoRepository<SourceConnector, String> {

    SourceConnector findByConnectionID(String connectionId);
    List<SourceConnector> findAllByConnectionIDIn(Set<String> connectionIds);

    List<SourceConnector> findByConnectionMasterStatusAndConnectionIDIn(String status, Set<String> connectionIds);

    List<SourceConnector> findByConnectionMasterStatusAndIsDeleted(String connectionMasterStatus,boolean isDeleted);
        
    @Query("{ 'connectionMasterStatus.$id': ?0 }")
    List<SourceConnector> findByConnectionMasterStatusId(ObjectId statusId);
    
    List<SourceConnector> findByAdapterId(String adapterId);

    void deleteByConnectionID(String connectionId);
    
}