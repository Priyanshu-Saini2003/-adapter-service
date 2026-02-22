package com.in2it.cats.adapter.v2.creational;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.adapter.entity.NormalizationEntity;
import com.in2it.cats.adapter.repo.NormalizationRepository;

@ExtendWith(MockitoExtension.class)
public class NormalizationBuilderTest {

    @Mock
    private NormalizationRepository normalizationRepository;

    @InjectMocks
    private NormalizationBuilder normalizationBuilder;

    @Test
    void cloneNormalization_shouldReturnClonedNormalization() {
        NormalizationEntity oldEntity = new NormalizationEntity();
        oldEntity.setId(new ObjectId().toString());

        NormalizationEntity savedEntity = new NormalizationEntity();
        savedEntity.setId(new ObjectId().toString());
        when(normalizationRepository.save(any(NormalizationEntity.class))).thenReturn(savedEntity);

        NormalizationEntity result = normalizationBuilder.cloneNormalization(oldEntity);

        assertNotNull(result);
        verify(normalizationRepository).save(any(NormalizationEntity.class));
    }

    @Test
    void updateNormalization_shouldReturnNull() {
        NormalizationEntity result = normalizationBuilder.updateNormalization();
        assertNull(result);
    }

    @Test
    void createNormalization_shouldReturnNull() {
        NormalizationEntity result = normalizationBuilder.createNormalization();
        assertNull(result);
    }
}
