package com.in2it.cats.adapter.repo.v2;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.in2it.cats.adapter.master.entity.EventClassificationTaggingEntity;


public interface EventClassificationTaggingRepository extends MongoRepository<EventClassificationTaggingEntity, String>{


	 @Aggregation(pipeline = {
	            "{ '$group': { '_id': '$event_category' } }"
	    })
    List<String> findDistinctEventCategories();
	 
	 @Aggregation(pipeline = {
			    "{ '$match': { 'eventCategory': { '$in': ?0 } } }",
			    "{ '$group': { '_id': '$associated_subcategory' } }",
			    "{ '$match': { '_id': { '$ne': null } } }"
			})
	  List<String> findAllAssociatedSubcategory(List<String> eventCategory);
	  
	  
	 @Aggregation(pipeline = {
			    "{ '$match': { 'eventCategory': { '$in': ?0 }, 'associatedSubcategory': { '$in': ?1 } } }",
			    "{ '$group': { '_id': '$low_level_Category' } }",
			    "{ '$match': { '_id': { '$ne': null } } }"
			})
	  List<String> findAllLowLevelCategory(List<String> eventCategory, List<String> associatedSubcategory);
	  
	  
	 @Aggregation(pipeline = {
			    "{ '$match': { 'eventCategory': { '$in': ?0 }, 'associatedSubcategory': { '$in': ?1 }, 'lowLevelCategory': { '$in': ?2 } } }",
			    "{ '$group': { '_id': '$event_type' } }",
			    "{ '$match': { '_id': { '$ne': null } } }"
			})
	  List<String> findAllEventType( List<String> eventCategory,  List<String> associatedSubcategory, List<String> lowLevelCategory);
}

