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

import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;
import com.in2it.cats.adapter.repo.v2.ClassificationV2Repository;

@ExtendWith(MockitoExtension.class)
public class ClassificationBuilderTest {

    @Mock
    private ClassificationV2Repository classificationV2Repository;

    @InjectMocks
    private ClassificationBuilder classificationBuilder;

    @Test
    void cloneClassification_shouldCloneAndSaveEntity() {
        ClassificationV2Entity oldEntity = new ClassificationV2Entity();
        oldEntity.setId("old-id");
        oldEntity.setNodeId("NodeId");

        ClassificationV2Entity result = classificationBuilder.cloneClassification(oldEntity);

        assertNotNull(result);
        assertNotEquals("old-id", result.getId());
        assertEquals("NodeId", result.getNodeId());

        ArgumentCaptor<ClassificationV2Entity> captor = ArgumentCaptor.forClass(ClassificationV2Entity.class);
        verify(classificationV2Repository).save(captor.capture());
        ClassificationV2Entity saved = captor.getValue();

        assertEquals(result, saved);
    }

    @Test
    void updateClassification_shouldReturnNull() {
        assertNull(classificationBuilder.updateClassification());
    }

    @Test
    void createClassification_shouldReturnNull() {
        assertNull(classificationBuilder.createClassification());
    }
}
