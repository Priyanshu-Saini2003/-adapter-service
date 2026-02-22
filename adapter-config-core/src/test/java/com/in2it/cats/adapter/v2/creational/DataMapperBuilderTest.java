package com.in2it.cats.adapter.v2.creational;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.adapter.entity.DataMapperEntity;
import com.in2it.cats.adapter.repo.DataMapperRepository;

@ExtendWith(MockitoExtension.class)
public class DataMapperBuilderTest {

    @Mock
    private DataMapperRepository dataMapperRepository;

    @InjectMocks
    private DataMapperBuilder dataMapperBuilder;

    @Test
    void cloneDataMapper_shouldCloneAndSaveEntity() {
        DataMapperEntity oldEntity = new DataMapperEntity();
        oldEntity.setId("old-id");
        oldEntity.setPipelineId("pipeline-1");

        DataMapperEntity savedEntity = new DataMapperEntity();
        when(dataMapperRepository.save(any(DataMapperEntity.class))).thenReturn(savedEntity);

        DataMapperEntity result = dataMapperBuilder.cloneDataMapper(oldEntity);

        assertNotNull(result);
        assertNotEquals("old-id", result.getId());

        ArgumentCaptor<DataMapperEntity> captor = ArgumentCaptor.forClass(DataMapperEntity.class);
        verify(dataMapperRepository).save(captor.capture());
    }

    @Test
    void updateDataMapper_shouldReturnNull() {
        assertNull(dataMapperBuilder.updateDataMapper());
    }

    @Test
    void createDataMapper_shouldReturnNull() {
        assertNull(dataMapperBuilder.createDataMapper());
    }
}
