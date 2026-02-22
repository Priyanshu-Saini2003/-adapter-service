package com.in2it.cats.adapter.repo.v2;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.InegrationToolEntity;

public interface InegrationToolRepository extends MongoRepository<InegrationToolEntity, String>{
	List<InegrationToolEntity> findAllByIntegrationDomainName(String name);
	List<InegrationToolEntity> findAllByAlertAction(String alertAction);
}
