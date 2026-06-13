package com.aizhineng.medical.analytics.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record DiagnosisAnalyticsRecord(
        String diagnosisId,
        LocalDate diagnosedAt,
        RiskLevel riskLevel,
        String diseaseName,
        List<String> symptoms,
        boolean aiAssisted,
        boolean aiHit,
        String department
) {
    public static final String UNCLASSIFIED = "Unclassified";

    public DiagnosisAnalyticsRecord {
        riskLevel = riskLevel == null ? RiskLevel.UNKNOWN : riskLevel;
        diseaseName = normalizeOrDefault(diseaseName);
        department = normalize(department);
        symptoms = symptoms == null
                ? List.of()
                : symptoms.stream()
                        .filter(Objects::nonNull)
                        .map(String::trim)
                        .filter(value -> !value.isEmpty())
                        .distinct()
                        .toList();
    }

    private static String normalizeOrDefault(String value) {
        String normalized = normalize(value);
        return normalized == null ? UNCLASSIFIED : normalized;
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
