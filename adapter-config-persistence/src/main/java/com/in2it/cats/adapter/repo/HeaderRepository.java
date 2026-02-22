package com.in2it.cats.adapter.repo;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.HeaderEntity;


@Repository
public interface HeaderRepository extends MongoRepository<HeaderEntity, String>{
	
	Optional<HeaderEntity> findByModuleNameAndTableNameAllIgnoreCase(String moduleName, String tableName);
}
