package com.aizhineng.medical.diagnosis.dto;

import com.aizhineng.medical.diagnosis.model.Gender;
import com.aizhineng.medical.diagnosis.model.Patient;

import java.time.Instant;
import java.time.LocalDate;

public record PatientResponse(
        Long id,
        String patientNo,
        String name,
        Gender gender,
        LocalDate birthDate,
        String phone,
        String identityNo,
        String allergies,
        String chronicDiseases,
        Instant createdAt
) {
    public static PatientResponse from(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getPatientNo(),
                patient.getName(),
                patient.getGender(),
                patient.getBirthDate(),
                patient.getPhone(),
                patient.getIdentityNo(),
                patient.getAllergies(),
                patient.getChronicDiseases(),
                patient.getCreatedAt()
        );
    }
}
