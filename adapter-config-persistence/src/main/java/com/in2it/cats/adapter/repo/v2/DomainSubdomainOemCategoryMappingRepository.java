package com.in2it.cats.adapter.repo.v2;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.in2it.cats.adapter.master.entity.DomainSubdomainOemCategoryMappingEntity;

@Repository
public interface DomainSubdomainOemCategoryMappingRepository extends MongoRepository<DomainSubdomainOemCategoryMappingEntity, String> {

    @Aggregation(pipeline = {
            "{ '$group': { '_id': '$domain' } }"
    })
    List<String> findDistinctDomains();

    @Aggregation(pipeline = {
            "{ '$match': { 'domain': ?0 } }",
            "{ '$group': { '_id': '$sub_domain' } }"
    })
    List<String> findDistinctSubDomainByDomain(String domain);

    @Aggregation(pipeline = {
            "{ '$match': { 'domain': ?0, 'sub_domain': ?1 } }",
            "{ '$group': { '_id': '$oem' } }"
    })
    List<String> findDistinctOemByDomainAndSubDomain(String domain, String subDomain);

    @Aggregation(pipeline = {
            "{ '$match': { 'domain': ?0, 'sub_domain': ?1, 'oem': ?2 } }",
            "{ '$group': { '_id': '$log_category' } }"
    })
    List<String> findDistinctLogCategory(String domain, String subDomain, String oem);

}
