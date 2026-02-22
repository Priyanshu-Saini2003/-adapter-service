package com.in2it.cats.adapter.repo.v2;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.IntegrationDomainEntity;


@Repository
public interface ThirdPartyIntegrationRepository extends MongoRepository<IntegrationDomainEntity, String>{

	
}
