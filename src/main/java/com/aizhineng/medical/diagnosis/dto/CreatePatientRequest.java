package com.aizhineng.medical.diagnosis.dto;

import com.aizhineng.medical.diagnosis.model.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreatePatientRequest(
        @NotBlank @Size(max = 80) String name,
        Gender gender,
        LocalDate birthDate,
        @Size(max = 32) String phone,
        @Size(max = 64) String identityNo,
        @Size(max = 128) String allergies,
        @Size(max = 256) String chronicDiseases
) {
}
