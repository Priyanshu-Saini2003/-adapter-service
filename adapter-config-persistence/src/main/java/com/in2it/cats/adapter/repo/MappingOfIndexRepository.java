package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.entity.MappingOfIndexEntity;

@Repository
public interface MappingOfIndexRepository extends MongoRepository<MappingOfIndexEntity, String>{
	
	Optional<MappingOfIndexEntity> findByConnectionId(String connectionId);

	List<MappingOfIndexEntity> findByIsDeletedFalse();

    @Query("{'data_lake_title': { $in: ?0 }}")
    List<MappingOfIndexEntity> findAllByDataLakeTitle(List<String> dataWareHouse);
    
    @Query("{ 'data_lake_id': ?0 }")
   List<MappingOfIndexEntity> findByDataLakeId(String dataLakeId);
    
    List<MappingOfIndexEntity> findAllByConnectionIdIn(Set<String> connectionIds);


    void deleteByConnectionId(String connectionId);
    
    @Query("{ 'mapping_index_connection_info.friendlyName' : ?0 }")
    Optional<MappingOfIndexEntity> findByFriendlyNameInMappingIndexWithTopics(String friendlyName);
}
