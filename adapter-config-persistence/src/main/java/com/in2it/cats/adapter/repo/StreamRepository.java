package com.in2it.cats.adapter.repo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.StreamInfoEntity;

public interface StreamRepository extends MongoRepository<StreamInfoEntity,String> {

    StreamInfoEntity findByConnectionId(String connectionId);
    StreamInfoEntity findByStreamName(String streamName);

    List<StreamInfoEntity> findAllByConnectionId(String connectionId);
    
    StreamInfoEntity  findByStreamNameAndConnectionId(String streamName,String connectionId);
    
    
                         
    
    
}
