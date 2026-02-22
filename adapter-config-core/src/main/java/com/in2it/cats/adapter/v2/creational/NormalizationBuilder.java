package com.in2it.cats.adapter.v2.creational;

import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.in2it.cats.adapter.entity.NormalizationEntity;
import com.in2it.cats.adapter.repo.NormalizationRepository;
@Component
@RequiredArgsConstructor
public class NormalizationBuilder {

    private final NormalizationRepository normalizationRepository;

    NormalizationEntity cloneNormalization(NormalizationEntity oldNormalization)
    {
        NormalizationEntity newNormalization = new NormalizationEntity();
        BeanUtils.copyProperties(oldNormalization,newNormalization);
        newNormalization.setId(new ObjectId().toString());
        newNormalization = normalizationRepository.save(newNormalization);
        return newNormalization;
    }

    NormalizationEntity updateNormalization()
    {
        return null;
    }

    NormalizationEntity createNormalization()
    {
        return null;
    }
}
