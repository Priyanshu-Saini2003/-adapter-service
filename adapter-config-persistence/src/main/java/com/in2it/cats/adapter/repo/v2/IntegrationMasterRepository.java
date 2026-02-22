package com.in2it.cats.adapter.repo.v2;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.IntegrationMasterEntity;


public interface IntegrationMasterRepository extends MongoRepository<IntegrationMasterEntity, String>{

	List<IntegrationMasterEntity> findAllByToolName(String toolName);

	IntegrationMasterEntity findByIntegrationName(String intgrationName);
	Optional<IntegrationMasterEntity> findByIntegrationNameAndToolName(String intgrationName, String toolName);
	
	List<IntegrationMasterEntity> findByToolName(String toolName);
	

}
