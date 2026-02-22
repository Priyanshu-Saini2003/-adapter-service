package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.DataNormalisationDatatypeMaster;

public interface DataNormalisationDatatypeMasterRepository extends MongoRepository<DataNormalisationDatatypeMaster,String> {
}
