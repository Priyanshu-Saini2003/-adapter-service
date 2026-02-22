package com.in2it.cats.adapter.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.SourceOperator;



public interface SourceOperatorRepository extends MongoRepository<SourceOperator, String>{

	Page<SourceOperator> findBySourceNameContainingAllIgnoreCase(Pageable pageable, String sourceName);
	
	Page<SourceOperator> findBySourceCategory(Pageable pageable, String sourceCategory);
}
