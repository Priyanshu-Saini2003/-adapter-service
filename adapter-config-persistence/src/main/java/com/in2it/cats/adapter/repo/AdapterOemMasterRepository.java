package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.AdapterOemMaster;

@Repository
public interface AdapterOemMasterRepository extends MongoRepository<AdapterOemMaster, String>{

}
