package com.in2it.cats.adapter.repo.v2;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.IServeMapperEntity;

public interface IServeMapperRepository extends MongoRepository<IServeMapperEntity, String>{

}
