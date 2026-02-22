package com.in2it.cats.adapter.repo.v2;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.v2.entity.AlertDefinitionEntity;

public interface AlertDefinitionRepository extends MongoRepository<AlertDefinitionEntity,String> {
    Optional<AlertDefinitionEntity> findByAlertName(String alertName);

    Page<AlertDefinitionEntity> findByAlertNameContainingIgnoreCase(String searchValue, Pageable pageable);
}
