package com.in2it.cats.adapter.repo;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.DataLakeRetentionPolicyEntity;


public interface DataLakeRetentionPolicyRepository extends MongoRepository<DataLakeRetentionPolicyEntity, String>{
	
	Optional<DataLakeRetentionPolicyEntity> findByDataLakeIdAndIsActive(String dataLakeId, boolean active);
	Optional<DataLakeRetentionPolicyEntity> findByIsActive(boolean active);
}
