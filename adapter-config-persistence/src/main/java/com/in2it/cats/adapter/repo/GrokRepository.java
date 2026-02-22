package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.in2it.cats.adapter.master.entity.GrokEntity;

public interface GrokRepository extends MongoRepository<GrokEntity,String> {

    Optional<GrokEntity> findByName(String name);

    @Query(value = "{}", fields = "{ 'name': 1 }")
    List<GrokEntity> findAllName();
}
