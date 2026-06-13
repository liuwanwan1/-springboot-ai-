package com.aizhineng.medical.analytics.dto;

import java.time.LocalDate;

public record AiHitRatePointDto(LocalDate date, long assistedCount, long hitCount, double hitRate) {
}
