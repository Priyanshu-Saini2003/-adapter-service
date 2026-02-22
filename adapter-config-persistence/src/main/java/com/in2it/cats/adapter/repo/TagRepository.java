package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.TagEntity;

@Repository
public interface TagRepository extends MongoRepository<TagEntity, String> {

}
