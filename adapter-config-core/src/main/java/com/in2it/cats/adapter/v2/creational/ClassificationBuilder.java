package com.in2it.cats.adapter.v2.creational;

import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.in2it.cats.adapter.entity.ClassificationEntity;
import com.in2it.cats.adapter.repo.v2.ClassificationV2Repository;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;

@Component
@RequiredArgsConstructor
public class ClassificationBuilder {

//    private ClassificationRepository classificationRepository;

    private final ClassificationV2Repository classificationV2Repository;

//    ClassificationEntity cloneClassification(ClassificationEntity oldClassification)
//    {
//        ClassificationEntity newClassification = new ClassificationEntity();
//        BeanUtils.copyProperties(oldClassification,newClassification);
//        newClassification.setId(new ObjectId().toString());
//        newClassification = classificationRepository.save(newClassification);
//        return newClassification;
//    }
    
    ClassificationV2Entity cloneClassification(ClassificationV2Entity oldClassification) {
    	ClassificationV2Entity newClassification = new ClassificationV2Entity();
    	BeanUtils.copyProperties(oldClassification,newClassification);
        newClassification.setId(new ObjectId().toString());
        classificationV2Repository.save(newClassification);
        return newClassification;
    }

    ClassificationEntity updateClassification()
    {
        return null;
    }

    ClassificationEntity createClassification()
    {
        return null;
    }


}
