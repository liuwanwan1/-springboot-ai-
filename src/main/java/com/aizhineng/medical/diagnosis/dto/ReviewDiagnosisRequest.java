package com.aizhineng.medical.diagnosis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewDiagnosisRequest(
        @NotBlank @Size(max = 160) String confirmedDisease,
        @NotBlank @Size(max = 80) String reviewer
) {
}
