package com.pradeep.highthroughput.entity;

import jakarta.persistence.*;
import lombok.Data;


import java.time.Instant;

@Entity
@Table(name = "minute_stats",
uniqueConstraints = @UniqueConstraint(columnNames = "minute_start"), indexes = @Index(name = "idx_minute_start", columnList = "minute_start"))
@Data
public class MinuteStat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;

    @Column(name = "minute_start",nullable = false,columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant minuteStart;

    @Column(name = "unique_id_count",nullable = false)
    private Long uniqueIdCount;
}
