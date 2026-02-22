package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.DefaultHeadersEntity;

public interface DefaultHeadersRepository extends MongoRepository<DefaultHeadersEntity, String>{

}
