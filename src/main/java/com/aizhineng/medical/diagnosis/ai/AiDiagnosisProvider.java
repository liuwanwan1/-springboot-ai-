package com.aizhineng.medical.diagnosis.ai;

import com.aizhineng.medical.diagnosis.model.AiDiagnosisInput;
import com.aizhineng.medical.diagnosis.model.AiDiagnosisPrediction;

public interface AiDiagnosisProvider {
    String providerName();

    AiDiagnosisPrediction diagnose(AiDiagnosisInput input);
}
