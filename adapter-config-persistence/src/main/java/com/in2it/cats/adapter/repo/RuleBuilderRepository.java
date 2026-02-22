package com.in2it.cats.adapter.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.entity.RuleBuilderEntity;

@Repository
public interface RuleBuilderRepository extends MongoRepository<RuleBuilderEntity, String>{
	boolean existsByRuleName(String ruleName);
	RuleBuilderEntity findByRuleName(String ruleName);
	RuleBuilderEntity findByRuleId(String ruleId);
}