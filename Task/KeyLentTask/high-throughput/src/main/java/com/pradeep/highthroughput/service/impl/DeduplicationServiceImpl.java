package com.pradeep.highthroughput.service.impl;

import com.pradeep.highthroughput.service.IDeduplicationService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeduplicationServiceImpl implements IDeduplicationService {

    private final ConcurrentHashMap<Instant, Set<String>> minuteToIds = new ConcurrentHashMap<>();


    @Override
    public boolean record(String id) {

        Instant minute = truncateToMinute(Instant.now());


        Set<String> ids = minuteToIds.computeIfAbsent(minute, m -> ConcurrentHashMap.newKeySet());


        return ids.add(id);
    }

    @Override
    public long countAndClear(Instant minuteStart) {
        Set<String> ids = minuteToIds.remove(minuteStart);
        return ids == null ? 0 : ids.size();
    }

    private Instant truncateToMinute(Instant instant){
        return instant.truncatedTo(ChronoUnit.MINUTES);
    }
}
