package com.in2it.cats.adapter.v2.creational;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;

@ExtendWith(MockitoExtension.class)
public class DataWarehouseBuilderTest {

    @Mock
    private WarehouseIndexSetRepository warehouseIndexSetRepository;

    @InjectMocks
    private DataWarehouseBuilder dataWarehouseBuilder;

    @Test
    void cloneWarehouse_shouldCloneAndSaveEntity() {
        WarehouseIndexSetEntity oldEntity = new WarehouseIndexSetEntity();
        oldEntity.setId("old-id");

        WarehouseIndexSetEntity savedEntity = new WarehouseIndexSetEntity();
        when(warehouseIndexSetRepository.save(any(WarehouseIndexSetEntity.class))).thenReturn(savedEntity);

        WarehouseIndexSetEntity result = dataWarehouseBuilder.cloneWarehouse(oldEntity);

        assertNotNull(result);
        assertEquals(savedEntity, result);

        ArgumentCaptor<WarehouseIndexSetEntity> captor = ArgumentCaptor.forClass(WarehouseIndexSetEntity.class);
        verify(warehouseIndexSetRepository).save(captor.capture());
    }

    @Test
    void updateWarehouse_shouldReturnNull() {
        assertNull(dataWarehouseBuilder.updateWarehouse());
    }

    @Test
    void createWarehouse_shouldReturnNull() {
        assertNull(dataWarehouseBuilder.createWarehouse());
    }
}
