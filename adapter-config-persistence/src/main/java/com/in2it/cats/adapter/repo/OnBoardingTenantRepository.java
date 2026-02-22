package com.in2it.cats.adapter.repo;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.entity.OnboardTenantEntity;

public interface OnBoardingTenantRepository extends MongoRepository<OnboardTenantEntity, String> {

    Optional<OnboardTenantEntity> findByProductNameIgnoreCase(String productName);

    Optional<OnboardTenantEntity> findByProductId(Integer userProductId);
}
