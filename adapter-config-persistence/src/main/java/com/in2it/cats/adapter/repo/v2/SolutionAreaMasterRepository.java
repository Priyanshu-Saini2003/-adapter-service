package com.in2it.cats.adapter.repo.v2;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.SolutionAreaEntity;

import java.util.List;

public interface SolutionAreaMasterRepository extends MongoRepository<SolutionAreaEntity, String> {
    List<SolutionAreaEntity> findAllByToolName(String toolName);

}
