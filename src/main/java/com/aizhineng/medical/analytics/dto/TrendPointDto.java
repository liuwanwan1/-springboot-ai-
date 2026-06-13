package com.aizhineng.medical.analytics.dto;

import java.time.LocalDate;

public record TrendPointDto(LocalDate date, long count) {
}
