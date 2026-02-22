package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.AlarmThresholdConditionEntity;

public interface AlarmThresholdConditionRepository extends MongoRepository<AlarmThresholdConditionEntity, String> {

}
