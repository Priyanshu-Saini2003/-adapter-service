package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.SubDomainEntity;

@Repository
public interface SubDomainRepository  extends MongoRepository<SubDomainEntity, String>{
	public List<SubDomainEntity> findAllByDomainId(String domainId);

    List<SubDomainEntity> findAllByIdIn(Set<String> subDomainIds);
}
