package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.NomalizationDateType;

public interface NomalizationDateRepository extends MongoRepository<NomalizationDateType, String>{

}
