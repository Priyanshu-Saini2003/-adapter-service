package com.in2it.cats.adapter.repo.v2;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.APIMethodEntity;

public interface APIMethodRepository extends MongoRepository<APIMethodEntity,String> {
}
