package com.pradeep.highthroughput.repository;

import com.pradeep.highthroughput.entity.MinuteStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface MinuteStatRepo extends JpaRepository<MinuteStat,Long> {
    Optional<MinuteStat> findByMinuteStart(Instant minuteStart);
}
