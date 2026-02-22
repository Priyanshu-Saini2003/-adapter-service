package com.in2it.cats.adapter.repo.v2;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.ScheduleEntity;

public interface ScheduleRepository extends MongoRepository<ScheduleEntity,String> {
}
