package com.aizhineng.medical.analytics.dto;

public record RiskDistributionDto(String riskLevel, String label, long count, double ratio) {
}
