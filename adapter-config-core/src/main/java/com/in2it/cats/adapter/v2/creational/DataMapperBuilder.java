package com.in2it.cats.adapter.v2.creational;


import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.in2it.cats.adapter.entity.DataMapperEntity;
import com.in2it.cats.adapter.repo.DataMapperRepository;

@Component
@RequiredArgsConstructor
public class DataMapperBuilder {

    private final DataMapperRepository dataMapperRepository;

    DataMapperEntity cloneDataMapper(DataMapperEntity oldDataMapper)
    {
        DataMapperEntity newDataMapper = new DataMapperEntity();
        BeanUtils.copyProperties(oldDataMapper,newDataMapper);
        newDataMapper.setId(new ObjectId().toString());
        newDataMapper =dataMapperRepository.save(newDataMapper);
        return newDataMapper;
    }

    DataMapperEntity updateDataMapper()
    {
        return null;
    }

    DataMapperEntity createDataMapper()
    {
        return null;
    }
}
