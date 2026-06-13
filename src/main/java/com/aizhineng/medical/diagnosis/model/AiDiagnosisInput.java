package com.aizhineng.medical.diagnosis.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record AiDiagnosisInput(
        Long patientId,
        Gender gender,
        LocalDate birthDate,
        String chiefComplaint,
        List<String> symptoms,
        Map<String, BigDecimal> indicators
) {
}
