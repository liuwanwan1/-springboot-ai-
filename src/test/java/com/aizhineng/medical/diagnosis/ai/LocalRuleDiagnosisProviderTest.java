package com.aizhineng.medical.diagnosis.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aizhineng.medical.analytics.model.RiskLevel;
import com.aizhineng.medical.diagnosis.model.AiDiagnosisInput;
import com.aizhineng.medical.diagnosis.model.AiDiagnosisPrediction;
import com.aizhineng.medical.diagnosis.model.Gender;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

class LocalRuleDiagnosisProviderTest {

    private final LocalRuleDiagnosisProvider provider = new LocalRuleDiagnosisProvider();

    @Test
    void identifiesCriticalCardiacPattern() {
        AiDiagnosisPrediction prediction = provider.diagnose(new AiDiagnosisInput(
                1L,
                Gender.MALE,
                null,
                "Chest pain for two hours",
                List.of("Chest pain", "Sweating"),
                Map.of("troponin", new BigDecimal("0.08"))
        ));

        assertEquals("Acute coronary syndrome", prediction.predictedDisease());
        assertEquals(RiskLevel.CRITICAL, prediction.riskLevel());
        assertTrue(prediction.confidenceScore().compareTo(new BigDecimal("0.9")) > 0);
    }

    @Test
    void fallsBackToGeneralMedicineWhenSignalsAreWeak() {
        AiDiagnosisPrediction prediction = provider.diagnose(new AiDiagnosisInput(
                1L,
                Gender.UNKNOWN,
                null,
                "Mild fatigue",
                List.of("Fatigue"),
                Map.of()
        ));

        assertEquals(RiskLevel.LOW, prediction.riskLevel());
        assertEquals("General Medicine", prediction.department());
    }
}
