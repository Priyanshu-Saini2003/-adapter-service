package com.in2it.cats.adapter.repo.v2;


import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity;
import org.springframework.data.mongodb.repository.Query;


public interface IntegrationInfoRepository extends MongoRepository<IntegrationInfoEntity, String> {
	
//	boolean existsByName(String name);
	boolean existsByNameAndIsActive(String name, boolean active);
	Page<IntegrationInfoEntity> findByNameContainingIgnoreCaseAndIsActive(String searchValue, boolean isActive,Pageable pageable);

	Page<IntegrationInfoEntity> findByIsActive(boolean isActive, Pageable pageable);

	@Aggregation(pipeline = {
		    "{'$match':{'apiInfo.description': ?0, 'schemaHeaderMappings.schemaName': ?1, 'isActive':true}}",
		    "{'$project': {'_id': 1, 'name': 1}}"
		})
	List<IntegrationInfoEntity> findBySelectedIntegrationAndSchemaName(String integrationName , String schemaName);

    @Query(
            value = "{ 'toolName': 'Runbook', 'schemaHeaderMappings.schemaName': ?0, 'isActive':true }",
            fields = "{ '_id': 1, 'name': 1 }"
    )
    List<IntegrationInfoEntity> findIdAndNameBySchemaName(String schemaName);
	
}
