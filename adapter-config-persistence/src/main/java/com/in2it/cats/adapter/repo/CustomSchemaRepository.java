package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.CustomSchemaEntity;

public interface CustomSchemaRepository extends MongoRepository<CustomSchemaEntity,String> {
}
