package com.pradeep.highthroughput.service.impl;

import com.pradeep.highthroughput.service.IDeduplicationService;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@AllArgsConstructor
public class DeduplicationServiceImpl implements IDeduplicationService {

    private final RedisTemplate<String, String> redisTemplate;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmm")
                    .withZone(ZoneOffset.UTC);


    @Override
    public boolean record(String id) {
        String key = buildKey(truncateToMinute(Instant.now()));

        Long added = redisTemplate.opsForSet().add(key,id);

              return  added != null && added == 1;

    }

    @Override
    public long count(Instant minuteStart) {
        String key = buildKey(minuteStart);


        Long size = redisTemplate.opsForSet().size(key);


        return size == null ? 0 : size;
    }



    private Instant truncateToMinute(Instant instant) {
        return instant.truncatedTo(ChronoUnit.MINUTES);
    }

    private String buildKey(Instant minute) {
        return "ids:" + FORMATTER.format(minute);
    }
}
