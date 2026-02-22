package com.in2it.cats.adapter.scheduler;

import com.in2it.cats.adapter.service.CuratorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CuratorSchedulerTest {

    @Mock
    private CuratorService curatorService;

    @InjectMocks
    private CuratorScheduler curatorScheduler;

    @Test
    void runCuratorCleanup_shouldInvokeCleanupService() {
        curatorScheduler.runCuratorCleanup();

        verify(curatorService, times(1)).cleanupOldIndicesByAlias();
    }
}
