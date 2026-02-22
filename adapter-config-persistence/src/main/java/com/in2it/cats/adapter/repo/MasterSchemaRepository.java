package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.MasterSchemaEntity;

@Repository
public interface MasterSchemaRepository extends MongoRepository<MasterSchemaEntity, String>{
	
	Optional<MasterSchemaEntity> findByFriendlyName(String friendlyName);

	List<MasterSchemaEntity> findByFriendlyNameIn(List<String> friendlyName);

}
