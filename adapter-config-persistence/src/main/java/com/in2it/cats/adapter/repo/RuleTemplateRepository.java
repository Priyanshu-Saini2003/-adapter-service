package com.in2it.cats.adapter.repo;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.entity.RuleTemplateEntity;

@Repository
public interface RuleTemplateRepository extends MongoRepository<RuleTemplateEntity, String>{

	public Optional<RuleTemplateEntity> findByRuleName(String ruleName);
	boolean existsByRuleName(String ruleName);
	
}
