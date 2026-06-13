package com.aizhineng.medical.diagnosis.ai;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Primary
@Component
public class MockAiDiagnosisProvider extends LocalRuleDiagnosisProvider {
    @Override
    public String providerName() {
        return "mock-rule-provider";
    }
}
