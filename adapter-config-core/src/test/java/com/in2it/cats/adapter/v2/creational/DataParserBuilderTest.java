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

import com.in2it.cats.adapter.v2.entity.ParsingEntity;
import com.in2it.cats.adapter.repo.v2.ParsingRepository;

@ExtendWith(MockitoExtension.class)
public class DataParserBuilderTest {

    @Mock
    private ParsingRepository parsingRepository;

    @InjectMocks
    private DataParserBuilder dataParserBuilder;

    @Test
    void cloneBucket_shouldCloneAndSaveEntity() {
        ParsingEntity oldEntity = new ParsingEntity();
        oldEntity.setId("old-id");
        oldEntity.setNodeId("node-1");

        ParsingEntity savedEntity = new ParsingEntity();
        when(parsingRepository.save(any(ParsingEntity.class))).thenReturn(savedEntity);

        ParsingEntity result = dataParserBuilder.cloneBucket(oldEntity);

        assertNotNull(result);
        assertNotEquals("old-id", result.getId());

        ArgumentCaptor<ParsingEntity> captor = ArgumentCaptor.forClass(ParsingEntity.class);
        verify(parsingRepository).save(captor.capture());
    }

    @Test
    void updateBucket_shouldReturnNull() {
        assertNull(dataParserBuilder.updateBucket());
    }

    @Test
    void createBucket_shouldReturnNull() {
        assertNull(dataParserBuilder.createBucket());
    }
}
