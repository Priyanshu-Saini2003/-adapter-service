package com.in2it.cats.adapter.repo.v2;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.IServeServiceSubServiceMappingEntity;

@Repository
public interface IServeAlertServiceRepository extends MongoRepository<IServeServiceSubServiceMappingEntity, String> {

    IServeServiceSubServiceMappingEntity findByAlertName(String alertName);

}
