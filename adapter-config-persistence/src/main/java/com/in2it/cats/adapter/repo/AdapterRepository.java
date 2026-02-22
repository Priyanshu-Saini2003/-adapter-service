package com.in2it.cats.adapter.repo;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.master.entity.DomainEntity;

@Repository
public interface AdapterRepository extends MongoRepository<TenantAdapterEntity, String> {
	public Optional<TenantAdapterEntity> findByAdapterName(String adapterName);
	List<TenantAdapterEntity> findByDomain(DomainEntity domain);

	List<TenantAdapterEntity> findAllByIdIn(Set<String> adapterIds);
	List<TenantAdapterEntity> findByDomainAndStatus(DomainEntity domainEntity, boolean status);
	List<TenantAdapterEntity> findByDomainAndStatusAndCustom(DomainEntity domain, boolean status, boolean custom);
	List<TenantAdapterEntity> findByCustomAndStatus(boolean custom, boolean status);
 
}
