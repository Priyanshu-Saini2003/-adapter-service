package com.in2it.cats.adapter.repo.v2;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.in2it.cats.adapter.v2.entity.EventClassificationEntity;


public interface EventClassificationRepository extends MongoRepository<EventClassificationEntity,String> {

    boolean existsByEventClassificationName(String signatureName);
    
    EventClassificationEntity findByEventClassificationIdAndIsDeleted(String eventClassificationId, boolean isDeleted);

    Page<EventClassificationEntity> findByIsDeleted(boolean deleted, Pageable pageable);
    Page<EventClassificationEntity> findByEventClassificationNameContainingIgnoreCaseAndIsDeleted(String eventClassificationName, boolean isDeleted, Pageable pageable);
    Optional<EventClassificationEntity> findByEventClassificationId(String eventClassificationId);
    @Query("{ 'event_classification_id' : { $in: ?0 } }")
    List<EventClassificationEntity> findAllByEventClassificationId(List<String> eventIds);

    List<EventClassificationEntity> findByEventClassificationIdIn(List<String> ids);
    
    List<EventClassificationEntity> findByEventClassificationIdInAndIsDeleted(List<String> eventClassificationIds, boolean deleted);
}
