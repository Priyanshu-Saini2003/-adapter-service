package com.in2it.cats.adapter.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.service.CuratorService;

import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

@Service
@Slf4j
public class CuratorScheduler {

    private final CuratorService curatorService;

    public CuratorScheduler(CuratorService curatorService) {
        this.curatorService = curatorService;
    }

    @Scheduled(cron = "0 0 */1 * * *") //every 1 hour
    @SchedulerLock(name = "curatorCleanupJob", lockAtLeastFor = "1m", lockAtMostFor = "10m")
    public void runCuratorCleanup() {
        log.debug("deletion of old index start");
        curatorService.cleanupOldIndicesByAlias();
        log.debug("deletion of old index completed");
    }
}
