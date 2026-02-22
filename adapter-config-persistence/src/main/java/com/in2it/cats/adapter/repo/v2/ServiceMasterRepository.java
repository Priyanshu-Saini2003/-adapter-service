package com.in2it.cats.adapter.repo.v2;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.ServiceEntity;

import java.util.List;

public interface ServiceMasterRepository extends MongoRepository<ServiceEntity, String> {
    List<ServiceEntity> findAllBySolutionAreaNameAndSubSolutionAreaName(String solutionAreaName, String subSolutionAreaName);
}
