package com.in2it.cats.adapter.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.aggregation.StringOperators.RegexFindAll;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.DataLakeCategoryMaster;

import java.util.List;

public interface DataLakeCategoryMasterRepository extends MongoRepository<DataLakeCategoryMaster, String> {
	Page<DataLakeCategoryMaster> findByTitleContainingIgnoreCase(String title, Pageable pageable);
	
	List<DataLakeCategoryMaster> findAllByTypeIn(List<String> types);
}