package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.AdapterTypeClassEntity;

public interface AdapterClassTypeRepository  extends MongoRepository<AdapterTypeClassEntity	, String>{

}
