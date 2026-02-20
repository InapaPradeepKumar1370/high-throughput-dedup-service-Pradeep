package com.pradeep.highthroughput.service;

import java.time.Instant;

public interface IDeduplicationService {
    boolean record(String id);

    long countAndClear(Instant minuteStart);
}
