package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.CustomApplicationInfoEntity;

public interface CustomApplicationInfoRepository extends MongoRepository<CustomApplicationInfoEntity,String> {

    CustomApplicationInfoEntity findByApplicationName(String applicationName);

    CustomApplicationInfoEntity findByRegisteredApplicationName(String value);
}
