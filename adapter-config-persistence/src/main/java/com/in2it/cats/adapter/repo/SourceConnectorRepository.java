
package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.SourceConnectionEntity;


public interface SourceConnectorRepository extends MongoRepository<SourceConnectionEntity, String> {

    Optional<SourceConnectionEntity> findByIndexName(String indexName);
    List<SourceConnectionEntity> findByConnectionId(String connectionId);
}

