package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;

public interface WarehouseIndexSetRepository extends MongoRepository<WarehouseIndexSetEntity, String> {

	 @Query("{'pipeline_id': ?0}")
     WarehouseIndexSetEntity findByPipelineId(String pipelineId);
	 
	 Optional<WarehouseIndexSetEntity> findByNodeId(String nodeId);

	@Query("{'warehouse_id': { $in: ?0 }}")
	List<WarehouseIndexSetEntity> findAllByWarehouseId(List<String> dataWareHouseId);

	List<WarehouseIndexSetEntity> findByWarehouseIdAndIndicesListIndexNameIn(String mappedId, List<String> mappingIndexes);

	@Query("{ 'pipeline_id': { $in: ?0 } }")
	List<WarehouseIndexSetEntity> findByPipelineId(List<String> pipelineIds);
	@Query("{ 'pipeline_id': ?0, 'node_id': ?1 }")
	Optional<WarehouseIndexSetEntity> findByPipelineIdAndNodeId(String pipelineId, String nodeId);
	
	@Query("{'friendly_name': ?0}")
	List<WarehouseIndexSetEntity> findByFriendlyName(String friendlyName);

	@Query(value = "{ 'pipeline_id': { $exists: true } }", count = true)
	long countByPipelineIdExists();

	@Query(value = "{ 'pipeline_id': { $exists: true } }")
	List<WarehouseIndexSetEntity> findAllWherePipelineIdExists();

	@Query(value = "{ 'connection_id': { $exists: true } }", count = true)
	long countByConnectionIdExists();


	@Query("{ 'indicesList.alias': ?0 }")
    WarehouseIndexSetEntity findByAliasInIndicesList(String alias);

	
	List<WarehouseIndexSetEntity> findAllByPipelineIdIn(Set<String> pipelineIds);

	List<WarehouseIndexSetEntity> findByPipelineIdNotNull();
}
