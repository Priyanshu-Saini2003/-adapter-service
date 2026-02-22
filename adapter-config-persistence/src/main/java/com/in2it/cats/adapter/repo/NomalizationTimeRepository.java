package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.NomalizationTimeType;

public interface NomalizationTimeRepository extends MongoRepository<NomalizationTimeType, String>{

}
