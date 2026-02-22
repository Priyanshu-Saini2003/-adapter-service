package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.RuleSeverityMaster;

public interface RuleSeverityMasterRepository extends MongoRepository<RuleSeverityMaster, String> {
}
