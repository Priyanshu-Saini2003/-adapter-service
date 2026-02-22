package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.TagEntity;

public interface AdapterTagRepository extends MongoRepository<TagEntity,String> {
}
