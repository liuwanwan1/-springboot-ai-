package com.aizhineng.medical.diagnosis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record SubmitDiagnosisRequest(
        @NotNull Long patientId,
        @NotBlank @Size(max = 512) String chiefComplaint,
        @Size(max = 40) List<@Size(max = 128) String> symptoms,
        Map<@Size(max = 80) String, BigDecimal> indicators
) {
}
