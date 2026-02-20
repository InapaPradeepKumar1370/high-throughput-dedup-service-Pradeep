package com.pradeep.highthroughput.service.impl;

import com.pradeep.highthroughput.entity.MinuteStat;
import com.pradeep.highthroughput.repository.MinuteStatRepo;
import com.pradeep.highthroughput.service.IAggregationService;
import com.pradeep.highthroughput.service.IDeduplicationService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@AllArgsConstructor
@Slf4j
public class AggregationServiceImpl implements IAggregationService {

    private final IDeduplicationService iDeduplicationService;
    private final MinuteStatRepo minuteStatRepo;

    @Override
    @Scheduled(cron = "0 * * * * *")// every minute at second 0
    public void aggregatePreviousMinute() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MINUTES);
        Instant previousMinute = now.minus(1, ChronoUnit.MINUTES);

        long uniqueCount = iDeduplicationService.countAndClear(previousMinute);

        log.info("{} -> {} unique ids ", previousMinute, uniqueCount);

        MinuteStat minuteStat = new MinuteStat();
        minuteStat.setMinuteStart(previousMinute);
        minuteStat.setUniqueIdCount(uniqueCount);

        minuteStatRepo.save(minuteStat);

    }
}
