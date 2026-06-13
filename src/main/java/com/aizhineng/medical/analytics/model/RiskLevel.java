package com.aizhineng.medical.analytics.model;

public enum RiskLevel {
    CRITICAL("Critical"),
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low"),
    UNKNOWN("Unknown");

    private final String label;

    RiskLevel(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean isHighRisk() {
        return this == CRITICAL || this == HIGH;
    }
}
