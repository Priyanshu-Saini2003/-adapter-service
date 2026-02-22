package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.entity.IntegrationEntity;

import java.util.Optional;

@Repository
public interface IntegrationEntityRepository extends MongoRepository<IntegrationEntity, String> {
    Optional<IntegrationEntity> findByRef(String ref);
}
