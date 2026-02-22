package com.in2it.cats.adapter.repo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.in2it.cats.adapter.master.entity.ConnectorEntity;

public interface ConnectorRepository extends MongoRepository<ConnectorEntity, String> {
    @Query("{ 'protocolId' : { $in: ?0 } }")
    List<ConnectorEntity> findAllByProtocolId(List<String> protocolId);

}
