package com.aizhineng.medical.diagnosis.model;

import com.aizhineng.medical.analytics.model.RiskLevel;

import java.math.BigDecimal;
import java.util.List;

public record AiDiagnosisPrediction(
        String predictedDisease,
        RiskLevel riskLevel,
        BigDecimal confidenceScore,
        String department,
        List<String> differentialDiagnoses,
        List<String> recommendations,
        String modelVersion
) {
    public AiDiagnosisPrediction {
        predictedDisease = textOrDefault(predictedDisease, "General condition");
        riskLevel = riskLevel == null ? RiskLevel.UNKNOWN : riskLevel;
        confidenceScore = normalizeConfidence(confidenceScore);
        department = textOrDefault(department, "General Medicine");
        differentialDiagnoses = differentialDiagnoses == null ? List.of() : List.copyOf(differentialDiagnoses);
        recommendations = recommendations == null ? List.of() : List.copyOf(recommendations);
        modelVersion = textOrDefault(modelVersion, "local-rule-v1");
    }

    private static BigDecimal normalizeConfidence(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal zero = BigDecimal.ZERO;
        BigDecimal one = BigDecimal.ONE;
        if (value.compareTo(zero) < 0) {
            return zero;
        }
        if (value.compareTo(one) > 0) {
            return one;
        }
        return value;
    }

    private static String textOrDefault(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }
}
