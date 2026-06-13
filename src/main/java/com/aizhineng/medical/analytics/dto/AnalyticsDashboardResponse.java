package com.aizhineng.medical.analytics.dto;

import java.time.Instant;
import java.util.List;

public record AnalyticsDashboardResponse(
        Instant generatedAt,
        DateRangeDto range,
        DiagnosisOverviewDto overview,
        List<RiskDistributionDto> riskDistribution,
        List<TrendSeriesDto> diseaseTrends,
        List<TrendSeriesDto> symptomTrends,
        AiHitRateDto aiHitRate
) {
    public AnalyticsDashboardResponse {
        riskDistribution = riskDistribution == null ? List.of() : List.copyOf(riskDistribution);
        diseaseTrends = diseaseTrends == null ? List.of() : List.copyOf(diseaseTrends);
        symptomTrends = symptomTrends == null ? List.of() : List.copyOf(symptomTrends);
    }
}
