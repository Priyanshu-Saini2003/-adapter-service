package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;

import java.util.List;


public interface ConnectorMasterStatusRepo extends MongoRepository<ConnectionMasterStatus,String>{
	ConnectionMasterStatus findByName(String name);
    List<ConnectionMasterStatus> findAllByIdIn(List<String> ids);


}

 

