package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.in2it.cats.adapter.entity.SaveQueryEntity;

public interface DataParsingLogicRepository extends MongoRepository<SaveQueryEntity,String> {

    Optional<String> findByQueryName(String logicName);

    @Query(value = "{}", fields = "{ 'applied_query': 1 }")
    List<SaveQueryEntity> findAllAppliedQuery();
}
