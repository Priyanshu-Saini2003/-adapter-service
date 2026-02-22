package com.in2it.cats.adapter.repo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.FrameworkMappingEntity;

@Repository
public interface FrameworkMappingRepository extends MongoRepository<FrameworkMappingEntity , String>{
	List<FrameworkMappingEntity> findAllByFrameWorkName(String frameWorkName);
}
