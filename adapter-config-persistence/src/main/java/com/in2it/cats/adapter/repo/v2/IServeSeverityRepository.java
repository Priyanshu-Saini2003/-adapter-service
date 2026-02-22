package com.in2it.cats.adapter.repo.v2;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.IServeSeverityEntity;

public interface IServeSeverityRepository extends MongoRepository<IServeSeverityEntity, String> {

}
