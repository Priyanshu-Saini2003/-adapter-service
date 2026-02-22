package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.ClassificationEntity;


public interface ClassificationRepository extends MongoRepository<ClassificationEntity, String> {



}
