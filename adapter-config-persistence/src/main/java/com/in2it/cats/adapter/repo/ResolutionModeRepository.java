package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.ResolutionModeMasterDataEntity;

public interface ResolutionModeRepository   extends MongoRepository<ResolutionModeMasterDataEntity, String>{

}
