package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.NormalizationEntity;


public interface NormalizationRepository extends MongoRepository<NormalizationEntity, String> {

}
