package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.ProtocolEntity;

@Repository
public interface ProtocolRepository extends MongoRepository<ProtocolEntity, String>{

	List<ProtocolEntity> findByProcessingTypeId(String processingType);

    List<ProtocolEntity> findAllByIdIn(Set<String> protocolIds);
}
