package com.aizhineng.medical.analytics.dto;

import java.util.List;

public record TrendSeriesDto(String name, long total, List<TrendPointDto> points) {
    public TrendSeriesDto {
        points = points == null ? List.of() : List.copyOf(points);
    }
}
