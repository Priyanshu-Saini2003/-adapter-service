package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.ParserTypeMasterData;

@Repository
public interface ParserTypeMasterDataRepository extends MongoRepository<ParserTypeMasterData	, String>{

}
