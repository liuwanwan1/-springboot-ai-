package com.aizhineng.medical.analytics.dto;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public record AnalyticsQuery(LocalDate startDate, LocalDate endDate, int days) {
    public static final int DEFAULT_DAYS = 30;

    public AnalyticsQuery {
        Objects.requireNonNull(startDate, "startDate must not be null");
        Objects.requireNonNull(endDate, "endDate must not be null");
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be on or before endDate");
        }
        long inclusiveDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (inclusiveDays > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("date range is too large");
        }
        days = (int) inclusiveDays;
    }

    public static AnalyticsQuery from(LocalDate startDate, LocalDate endDate, Integer days, Clock clock) {
        Objects.requireNonNull(clock, "clock must not be null");
        LocalDate resolvedEndDate = endDate == null ? LocalDate.now(clock) : endDate;
        int resolvedDays = normalizeDays(days);
        LocalDate resolvedStartDate = startDate == null
                ? resolvedEndDate.minusDays(resolvedDays - 1L)
                : startDate;
        return new AnalyticsQuery(resolvedStartDate, resolvedEndDate, resolvedDays);
    }

    public DateRangeDto toDateRangeDto() {
        return new DateRangeDto(startDate, endDate, days);
    }

    private static int normalizeDays(Integer days) {
        if (days == null) {
            return DEFAULT_DAYS;
        }
        return Math.max(1, days);
    }
}
