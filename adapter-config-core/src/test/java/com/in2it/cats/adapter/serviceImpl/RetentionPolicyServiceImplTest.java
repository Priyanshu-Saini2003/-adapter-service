package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.RetentionPolicyRequestDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.DataLakeRetentionPolicyEntity;
import com.in2it.cats.adapter.repo.DataLakeRetentionPolicyRepository;

@ExtendWith(MockitoExtension.class)
public class RetentionPolicyServiceImplTest {
	
	@InjectMocks
	private RetentionPolicyServiceImpl retentionPolicyServiceImpl;
	
	@Mock
	private DataLakeRetentionPolicyRepository dataLakeRetentionPolicyRepository;
	
	@Mock
	private DataLakeServiceImpl dataLakeServiceImpl;
	
	@Test
    void testReturnExistingPolicyWhenNoChanges() {

        DataLakeRetentionPolicyEntity existing = new DataLakeRetentionPolicyEntity();
        existing.setId("SampleId");
        existing.setRetentionDays(10);
        existing.setRetentionSize(100);
        existing.setArchivalEnable(true);
        existing.setActive(true);

        when(dataLakeRetentionPolicyRepository.findByIsActive(true)).thenReturn(Optional.of(existing));

        RetentionPolicyRequestDTO req = new RetentionPolicyRequestDTO();
        req.setUpdate(true);
        req.setRetentionDays(10);
        req.setRetentionSize(100);
        req.setArchivalEnable(true);

        String result = retentionPolicyServiceImpl.createAndUpdateRetentionPolicy(req);

        assertEquals("SampleId", result);
        verify(dataLakeRetentionPolicyRepository, never()).saveAll(any());
    }

    @Test
    void testTotalSizeZeroFetchAvailableSpace() {

        DataLakeRetentionPolicyEntity existing = new DataLakeRetentionPolicyEntity();
        existing.setId("POLICY1");
        existing.setActive(true);
        existing.setTotalDataLakeSize(0);
        existing.setAvailableSize(0);

        when(dataLakeRetentionPolicyRepository.findByIsActive(true)).thenReturn(Optional.of(existing));
        when(dataLakeServiceImpl.getAvailableSpace()).thenReturn(Map.of(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE, "500 GB"));

        RetentionPolicyRequestDTO req = new RetentionPolicyRequestDTO();
        req.setUpdate(false);
        req.setRetentionSize(100);
        req.setRetentionDays(5);
        req.setArchivalEnable(false);

        DataLakeRetentionPolicyEntity inactive = new DataLakeRetentionPolicyEntity();
        inactive.setActive(false);
        DataLakeRetentionPolicyEntity active = new DataLakeRetentionPolicyEntity();
        active.setId("NEWID123");
        active.setActive(true);

        when(dataLakeRetentionPolicyRepository.saveAll(any())).thenReturn(List.of(inactive, active));

        String result = retentionPolicyServiceImpl.createAndUpdateRetentionPolicy(req);

        assertEquals("NEWID123", result);
    }

    @Test
    void testUpdateTrueUsesExistingAvailableSize() {

        DataLakeRetentionPolicyEntity existing = new DataLakeRetentionPolicyEntity();
        existing.setId("ABC");
        existing.setActive(true);
        existing.setTotalDataLakeSize(500);
        existing.setAvailableSize(300);

        when(dataLakeRetentionPolicyRepository.findByIsActive(true)).thenReturn(Optional.of(existing));

        RetentionPolicyRequestDTO req = new RetentionPolicyRequestDTO();
        req.setUpdate(true);
        req.setRetentionDays(30);
        req.setRetentionSize(50);
        req.setArchivalEnable(false);

        DataLakeRetentionPolicyEntity inactive = new DataLakeRetentionPolicyEntity();
        inactive.setActive(false);
        DataLakeRetentionPolicyEntity active = new DataLakeRetentionPolicyEntity();
        active.setId("XYZ");
        active.setActive(true);

        when(dataLakeRetentionPolicyRepository.saveAll(any())).thenReturn(List.of(inactive, active));

        String result = retentionPolicyServiceImpl.createAndUpdateRetentionPolicy(req);

        assertEquals("XYZ", result);
    }

    @Test
    void testUpdateFalseReducesAvailableSpace() {

        DataLakeRetentionPolicyEntity existing = new DataLakeRetentionPolicyEntity();
        existing.setId("P1");
        existing.setActive(true);
        existing.setTotalDataLakeSize(500);
        existing.setAvailableSize(200);

        when(dataLakeRetentionPolicyRepository.findByIsActive(true)).thenReturn(Optional.of(existing));

        RetentionPolicyRequestDTO req = new RetentionPolicyRequestDTO();
        req.setUpdate(false);
        req.setRetentionSize(50);
        req.setRetentionDays(7);
        req.setArchivalEnable(false);

        DataLakeRetentionPolicyEntity inactive = new DataLakeRetentionPolicyEntity();
        inactive.setActive(false);
        DataLakeRetentionPolicyEntity active = new DataLakeRetentionPolicyEntity();
        active.setId("P2");
        active.setActive(true);

        when(dataLakeRetentionPolicyRepository.saveAll(any())).thenReturn(List.of(inactive, active));

        String result = retentionPolicyServiceImpl.createAndUpdateRetentionPolicy(req);

        assertEquals("P2", result);
    }

    @Test
    void testMemoryExceededThrowsException() {

        DataLakeRetentionPolicyEntity existing = new DataLakeRetentionPolicyEntity();
        existing.setActive(true);
        existing.setTotalDataLakeSize(100);
        existing.setAvailableSize(20);

        when(dataLakeRetentionPolicyRepository.findByIsActive(true)).thenReturn(Optional.of(existing));

        RetentionPolicyRequestDTO req = new RetentionPolicyRequestDTO();
        req.setUpdate(false);
        req.setRetentionSize(50);
        req.setRetentionDays(2);

        assertThrows(CatsCustomException.class,() -> retentionPolicyServiceImpl.createAndUpdateRetentionPolicy(req)
        );
    }

}
