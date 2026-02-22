package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.NodeDetails;

public interface NodeDetailsRepository extends MongoRepository<NodeDetails, String>{

}
