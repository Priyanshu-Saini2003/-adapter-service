package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.SchemaDetailsMaster;


@Repository
public interface SchemaDetailsMasterRepository extends MongoRepository<SchemaDetailsMaster, String>{
	
	Optional<SchemaDetailsMaster> findBySchemaName(String schemaName);

    List<SchemaDetailsMaster> findAllBySchemaNameIn(List<String> schemaNames);
}
