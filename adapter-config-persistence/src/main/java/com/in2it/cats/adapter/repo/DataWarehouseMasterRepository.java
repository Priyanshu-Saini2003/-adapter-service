package com.in2it.cats.adapter.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.DataWarehouseMaster;

public interface DataWarehouseMasterRepository extends MongoRepository<DataWarehouseMaster,String> {
	Page<DataWarehouseMaster> findByTitleContainingAllIgnoreCase(String title, Pageable pageable);
}
