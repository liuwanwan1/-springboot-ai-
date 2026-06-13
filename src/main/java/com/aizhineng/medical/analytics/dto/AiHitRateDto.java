package com.aizhineng.medical.analytics.dto;

import java.util.List;

public record AiHitRateDto(
        long aiAssistedDiagnoses,
        long aiHitDiagnoses,
        long aiMissedDiagnoses,
        double hitRate,
        double coverageRate,
        List<AiHitRatePointDto> daily
) {
    public AiHitRateDto {
        daily = daily == null ? List.of() : List.copyOf(daily);
    }
}
