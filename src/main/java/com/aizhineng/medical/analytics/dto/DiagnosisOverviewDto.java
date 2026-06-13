package com.aizhineng.medical.analytics.dto;

public record DiagnosisOverviewDto(
        long totalDiagnoses,
        long highRiskDiagnoses,
        double highRiskRate,
        long aiAssistedDiagnoses,
        double aiCoverageRate,
        long uniqueDiseases,
        long uniqueSymptoms,
        double averageDailyDiagnoses
) {
}
