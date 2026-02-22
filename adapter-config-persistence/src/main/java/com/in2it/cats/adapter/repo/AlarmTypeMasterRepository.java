package com.in2it.cats.adapter.repo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.AlarmTypeMaster;

public interface AlarmTypeMasterRepository extends MongoRepository<AlarmTypeMaster, String> {
	List<AlarmTypeMaster> findAllByIdIn(List<String> alarmActionIds);
}
