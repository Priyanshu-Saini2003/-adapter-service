package com.in2it.cats.adapter.repo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.ConfigData;

@Repository
public interface ConfigDataRepository extends MongoRepository<ConfigData, String> {

    ConfigData findByType(String type);
    
    List<ConfigData> findByTypeIn(List<String> requiredTypes);

}
