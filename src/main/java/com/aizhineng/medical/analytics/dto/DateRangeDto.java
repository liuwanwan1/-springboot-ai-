package com.aizhineng.medical.analytics.dto;

import java.time.LocalDate;

public record DateRangeDto(LocalDate startDate, LocalDate endDate, int days) {
}
