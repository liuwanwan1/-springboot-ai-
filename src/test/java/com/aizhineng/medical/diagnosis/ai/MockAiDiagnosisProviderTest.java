package com.aizhineng.medical.diagnosis.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.aizhineng.medical.analytics.model.RiskLevel;
import com.aizhineng.medical.diagnosis.model.AiDiagnosisInput;
import com.aizhineng.medical.diagnosis.model.AiDiagnosisPrediction;
import com.aizhineng.medical.diagnosis.model.Gender;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MockAiDiagnosisProviderTest {
    private final MockAiDiagnosisProvider provider = new MockAiDiagnosisProvider();

    @Test
    void reusesLocalRuleEngineWithMockProviderName() {
        AiDiagnosisPrediction prediction = provider.diagnose(new AiDiagnosisInput(
                1L,
                Gender.MALE,
                null,
                "fever and cough",
                List.of("fever", "cough"),
                Map.of("temperature", new BigDecimal("38.5"))
        ));

        assertEquals("mock-rule-provider", provider.providerName());
        assertEquals("Respiratory infection", prediction.predictedDisease());
        assertEquals(RiskLevel.MEDIUM, prediction.riskLevel());
    }
}
