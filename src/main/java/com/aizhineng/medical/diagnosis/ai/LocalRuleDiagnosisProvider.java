package com.aizhineng.medical.diagnosis.ai;

import com.aizhineng.medical.analytics.model.RiskLevel;
import com.aizhineng.medical.diagnosis.model.AiDiagnosisInput;
import com.aizhineng.medical.diagnosis.model.AiDiagnosisPrediction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class LocalRuleDiagnosisProvider implements AiDiagnosisProvider {
    private static final String MODEL_VERSION = "local-rule-v1.0.0";

    @Override
    public String providerName() {
        return "local-rule-engine";
    }

    @Override
    public AiDiagnosisPrediction diagnose(AiDiagnosisInput input) {
        Set<String> symptoms = normalizeSymptoms(input.symptoms());
        Map<String, BigDecimal> indicators = input.indicators() == null ? Map.of() : input.indicators();

        BigDecimal systolic = indicator(indicators, "systolic_bp", "systolic", "sbp");
        BigDecimal diastolic = indicator(indicators, "diastolic_bp", "diastolic", "dbp");
        BigDecimal fastingGlucose = indicator(indicators, "fasting_glucose", "glucose");
        BigDecimal randomGlucose = indicator(indicators, "random_glucose");
        BigDecimal temperature = indicator(indicators, "temperature", "body_temperature");
        BigDecimal spo2 = indicator(indicators, "spo2", "oxygen_saturation");
        BigDecimal troponin = indicator(indicators, "troponin", "ctni");

        if ((contains(symptoms, "chest pain") || contains(symptoms, "chest tightness"))
                && greaterThan(troponin, "0.04")) {
            return prediction(
                    "Acute coronary syndrome",
                    RiskLevel.CRITICAL,
                    "0.9300",
                    "Emergency",
                    List.of("Pulmonary embolism", "Aortic dissection", "Acute myocarditis"),
                    List.of("Activate emergency pathway", "Order ECG and cardiac enzyme series", "Request cardiology review")
            );
        }

        if (greaterOrEqual(systolic, "180") || greaterOrEqual(diastolic, "120")) {
            return prediction(
                    "Hypertensive crisis",
                    RiskLevel.HIGH,
                    "0.8700",
                    "Cardiology",
                    List.of("Secondary hypertension", "Acute stroke", "Renal artery stenosis"),
                    List.of("Recheck blood pressure", "Assess target-organ damage", "Arrange urgent clinician review")
            );
        }

        if (greaterOrEqual(fastingGlucose, "7.0")
                || greaterOrEqual(randomGlucose, "11.1")
                || (contains(symptoms, "thirst") && contains(symptoms, "polyuria"))) {
            return prediction(
                    "Diabetes mellitus",
                    RiskLevel.MEDIUM,
                    "0.7800",
                    "Endocrinology",
                    List.of("Stress hyperglycemia", "Type 1 diabetes", "Type 2 diabetes"),
                    List.of("Order HbA1c", "Review diet and medication history", "Schedule endocrine follow-up")
            );
        }

        if (contains(symptoms, "fever") && (contains(symptoms, "cough") || greaterOrEqual(temperature, "38"))) {
            RiskLevel risk = lessThan(spo2, "93") ? RiskLevel.HIGH : RiskLevel.MEDIUM;
            return prediction(
                    "Respiratory infection",
                    risk,
                    "0.7400",
                    "Respiratory Medicine",
                    List.of("Influenza", "Community-acquired pneumonia", "COVID-like viral infection"),
                    List.of("Check blood routine and CRP", "Consider chest imaging", "Monitor oxygen saturation")
            );
        }

        return prediction(
                "General internal medicine condition",
                RiskLevel.LOW,
                "0.5600",
                "General Medicine",
                List.of("Functional disorder", "Early-stage infection", "Metabolic abnormality"),
                List.of("Collect additional history", "Review vital signs", "Arrange physician triage")
        );
    }

    private static AiDiagnosisPrediction prediction(String disease, RiskLevel riskLevel, String confidence,
                                                    String department, List<String> differentials,
                                                    List<String> recommendations) {
        return new AiDiagnosisPrediction(
                disease,
                riskLevel,
                new BigDecimal(confidence),
                department,
                differentials,
                recommendations,
                MODEL_VERSION
        );
    }

    private static Set<String> normalizeSymptoms(List<String> symptoms) {
        if (symptoms == null) {
            return Set.of();
        }
        return symptoms.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(value -> value.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
    }

    private static boolean contains(Set<String> symptoms, String needle) {
        return symptoms.stream().anyMatch(symptom -> symptom.contains(needle));
    }

    private static BigDecimal indicator(Map<String, BigDecimal> indicators, String... aliases) {
        for (String alias : aliases) {
            for (Map.Entry<String, BigDecimal> entry : indicators.entrySet()) {
                if (entry.getKey() != null && entry.getKey().trim().equalsIgnoreCase(alias)) {
                    return entry.getValue();
                }
            }
        }
        return null;
    }

    private static boolean greaterOrEqual(BigDecimal value, String threshold) {
        return value != null && value.compareTo(new BigDecimal(threshold)) >= 0;
    }

    private static boolean greaterThan(BigDecimal value, String threshold) {
        return value != null && value.compareTo(new BigDecimal(threshold)) > 0;
    }

    private static boolean lessThan(BigDecimal value, String threshold) {
        return value != null && value.compareTo(new BigDecimal(threshold)) < 0;
    }
}
