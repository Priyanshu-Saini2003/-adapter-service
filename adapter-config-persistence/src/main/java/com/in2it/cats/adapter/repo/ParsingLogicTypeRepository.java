package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.ParsingLogicTypeEntiy;

@Repository
public interface ParsingLogicTypeRepository extends MongoRepository<ParsingLogicTypeEntiy, String>{

}
