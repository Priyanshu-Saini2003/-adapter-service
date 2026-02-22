package com.in2it.cats.adapter.repo.v2;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.SubSolutionAreaEntity;

import java.util.List;

public interface SubSolutionAreaMasterRepository extends MongoRepository<SubSolutionAreaEntity, String> {
    List<SubSolutionAreaEntity> findAllBySolutionAreaName(String solutionAreaName);
}
