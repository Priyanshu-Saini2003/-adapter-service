package com.in2it.cats.adapter.repo.v2;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.IserveCiDetailsMappingEntity;
import java.util.Optional;

public interface IserveCiDetailsMappingRepository extends MongoRepository<IserveCiDetailsMappingEntity, String> {

    Optional<IserveCiDetailsMappingEntity> findFirstBy();

}
